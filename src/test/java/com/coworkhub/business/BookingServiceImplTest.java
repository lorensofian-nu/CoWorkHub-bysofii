package com.coworkhub.business;

import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.service.CurrentUserService;
import com.coworkhub.business.service.impl.BookingServiceImpl;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.BookingRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Pruebas de RN-02, RN-03, RN-07 y RN-08 con la hora fijada por el Clock inyectado.
 * Ahora = 2026-12-14 08:00 (America/Argentina/Buenos_Aires).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private AdditionalServiceRepository additionalServiceRepository;
    @Mock
    private CurrentUserService currentUserService;

    private BookingServiceImpl service;
    private Member member;
    private Room room;

    @BeforeEach
    void setUp() {
        Clock fijo = Clock.fixed(Instant.parse("2026-12-14T11:00:00Z"),
                ZoneId.of("America/Argentina/Buenos_Aires"));
        service = new BookingServiceImpl(bookingRepository, roomRepository, memberRepository,
                additionalServiceRepository, currentUserService, fijo);

        Location sede = new Location();
        sede.setId(1L);
        sede.setOpeningTime(LocalTime.of(8, 0));
        sede.setClosingTime(LocalTime.of(20, 0));

        room = new Room();
        room.setId(1L);
        room.setName("Sala A");
        room.setCapacity(10);
        room.setHourlyRate(new BigDecimal("1000.00"));
        room.setActive(true);
        room.setLocation(sede);

        MembershipPlan plan = new MembershipPlan();
        plan.setId(1L);
        plan.setIncludedHoursPerMonth(10);
        plan.setOverageDiscount(new BigDecimal("0.20"));
        plan.setMaxActiveBookings(3);

        member = new Member();
        member.setId(1L);
        member.setStatus(MemberStatus.ACTIVE);
        member.setPlan(plan);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.countByMemberIdAndStatusInAndStartTimeGreaterThanEqual(
                eq(1L), anyList(), any(LocalDateTime.class))).thenReturn(0L);
        when(bookingRepository.findOverlapping(eq(1L), anyList(), any(), any())).thenReturn(List.of());
        when(additionalServiceRepository.findAllById(any())).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(99L);
            return b;
        });
    }

    private void conHorasUsadasEsteMes(long horas) {
        Booking usada = new Booking();
        usada.setStartTime(LocalDateTime.of(2026, 12, 1, 10, 0));
        usada.setEndTime(usada.getStartTime().plusHours(horas));
        when(bookingRepository.findByMemberIdAndStatusInAndStartTimeBetweenOrderByStartTimeAsc(
                eq(1L), anyList(), any(), any())).thenReturn(List.of(usada));
    }

    private BookingRequest pedido(LocalDateTime inicio, LocalDateTime fin) {
        return new BookingRequest(1L, 1L, inicio, fin, 3, List.of());
    }

    @Test
    void rn07_horasDentroDelPlanNoSeCobran() {
        conHorasUsadasEsteMes(8); // quedan 2 incluidas; la reserva dura 2 h
        var respuesta = service.crear(pedido(
                LocalDateTime.of(2026, 12, 20, 10, 0), LocalDateTime.of(2026, 12, 20, 12, 0)));
        assertEquals(new BigDecimal("0.00"), respuesta.roomCost());
        assertEquals(new BigDecimal("0.00"), respuesta.totalCost());
    }

    @Test
    void rn07_excedenteSeCobraConDescuentoDelPlan() {
        conHorasUsadasEsteMes(9); // queda 1 incluida; 1 h excedente: 1000 * (1 - 0.20) = 800
        var respuesta = service.crear(pedido(
                LocalDateTime.of(2026, 12, 20, 10, 0), LocalDateTime.of(2026, 12, 20, 12, 0)));
        assertEquals(new BigDecimal("800.00"), respuesta.roomCost());
    }

    @Test
    void rn01_horarioCruzadoRechazado() {
        Booking ocupante = new Booking();
        when(bookingRepository.findOverlapping(eq(1L), anyList(), any(), any()))
                .thenReturn(List.of(ocupante));
        ConflictException ex = assertThrows(ConflictException.class, () -> service.crear(pedido(
                LocalDateTime.of(2026, 12, 20, 11, 0), LocalDateTime.of(2026, 12, 20, 12, 0))));
        assertEquals("RN-01", ex.getCodigo());
    }

    @Test
    void rn02_duracionDe45MinutosRechazada() {
        ConflictException ex = assertThrows(ConflictException.class, () -> service.crear(pedido(
                LocalDateTime.of(2026, 12, 20, 10, 0), LocalDateTime.of(2026, 12, 20, 10, 45))));
        assertEquals("RN-02", ex.getCodigo());
    }

    @Test
    void rn03_reservaSinAnticipacionRechazada() {
        // Ahora son las 08:00; reservar a las 08:30 incumple la anticipacion de 1 h.
        ConflictException ex = assertThrows(ConflictException.class, () -> service.crear(pedido(
                LocalDateTime.of(2026, 12, 14, 8, 30), LocalDateTime.of(2026, 12, 14, 9, 30))));
        assertEquals("RN-03", ex.getCodigo());
    }

    private Booking reservaFutura(long horasDesdeAhora, String costoSala) {
        Booking booking = new Booking();
        booking.setId(7L);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setStartTime(LocalDateTime.of(2026, 12, 14, 8, 0).plusHours(horasDesdeAhora));
        booking.setEndTime(booking.getStartTime().plusHours(2));
        booking.setRoomCost(new BigDecimal(costoSala));
        booking.setRoom(room);
        booking.setMember(member);
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking));
        return booking;
    }

    @Test
    void rn08_cancelarCon5HorasCobraEl50PorcientoDeLaSala() {
        Booking booking = reservaFutura(5, "1000.00");
        var respuesta = service.cancelar(7L);
        assertEquals(BookingStatus.CANCELLED, respuesta.status());
        assertEquals(new BigDecimal("500.00"), respuesta.cancellationFee());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void rn08_cancelarConMasDe24HorasEsSinCargo() {
        reservaFutura(30, "1000.00");
        var respuesta = service.cancelar(7L);
        assertEquals(new BigDecimal("0.00"), respuesta.cancellationFee());
    }

    @Test
    void rn08_cancelarConMenosDe2HorasEsRechazado() {
        reservaFutura(1, "1000.00");
        ConflictException ex = assertThrows(ConflictException.class, () -> service.cancelar(7L));
        assertEquals("RN-08", ex.getCodigo());
    }
}
