package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BadRequestException;
import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.BookingService;
import com.coworkhub.business.service.CurrentUserService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingItem;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.AddServiceRequest;
import com.coworkhub.presentation.dto.BookingItemRequest;
import com.coworkhub.presentation.dto.BookingRequest;
import com.coworkhub.presentation.dto.BookingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {

    private static final List<BookingStatus> ESTADOS_ACTIVOS =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);
    private static final List<BookingStatus> ESTADOS_CONSUMO =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.COMPLETED);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final MemberRepository memberRepository;
    private final AdditionalServiceRepository additionalServiceRepository;
    private final CurrentUserService currentUserService;
    private final Clock clock;

    public BookingServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
                              MemberRepository memberRepository,
                              AdditionalServiceRepository additionalServiceRepository,
                              CurrentUserService currentUserService, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.memberRepository = memberRepository;
        this.additionalServiceRepository = additionalServiceRepository;
        this.currentUserService = currentUserService;
        this.clock = clock;
    }

    @Override
    // READ_COMMITTED: tras esperar el bloqueo pesimista de la sala (RN-01), la segunda
    // transaccion debe ver la reserva ya confirmada por la primera; con REPEATABLE READ
    // seguiria leyendo su snapshot anterior y daria las dos por validas.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse crear(BookingRequest request) {
        Long miembroId = request.memberId();
        if (miembroId == null && currentUserService.esMember()) {
            miembroId = currentUserService.miembroIdActual().orElse(null);
        }
        if (miembroId == null) {
            throw new BadRequestException("El miembro es obligatorio");
        }
        currentUserService.verificarMiembroPropio(miembroId);

        Member member = memberRepository.findById(miembroId)
                .orElseThrow(() -> new NotFoundException("El miembro no existe"));
        // RN-01 (concurrencia): se bloquea la fila de la sala hasta el commit, asi dos
        // solicitudes simultaneas no pueden pasar ambas la verificacion de cruce.
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new NotFoundException("La sala no existe"));
        Map<Long, Integer> serviciosPorId = agruparServicios(request.services());
        Map<Long, AdditionalService> servicios = resolverServicios(serviciosPorId.keySet());

        validarReserva(request, member, room);

        if (!bookingRepository.findOverlapping(room.getId(), ESTADOS_ACTIVOS,
                request.startTime(), request.endTime()).isEmpty()) {
            throw new ConflictException("La sala ya esta reservada en ese horario", "RN-01");
        }

        Booking booking = new Booking();
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setAttendees(request.attendees());
        booking.setStatus(BookingStatus.PENDING);
        booking.setRoom(room);
        booking.setMember(member);

        BigDecimal servicesCost = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entrada : serviciosPorId.entrySet()) {
            AdditionalService service = servicios.get(entrada.getKey());
            BookingItem item = new BookingItem();
            item.setBooking(booking);
            item.setService(service);
            item.setQuantity(entrada.getValue());
            item.setAppliedUnitPrice(service.getUnitPrice());
            booking.getItems().add(item);
            servicesCost = servicesCost.add(
                    service.getUnitPrice().multiply(BigDecimal.valueOf(entrada.getValue())));
        }

        BigDecimal roomCost = calcularCostoSala(request, member, room);
        booking.setRoomCost(roomCost);
        booking.setServicesCost(servicesCost.setScale(2, RoundingMode.HALF_UP));
        booking.setTotalCost(roomCost.add(booking.getServicesCost()));
        booking.setCancellationFee(BigDecimal.ZERO);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse obtenerPorId(Long id) {
        Booking booking = bookingRepository.findByIdWithItems(id)
                .orElseThrow(() -> new NotFoundException("La reserva no existe"));
        currentUserService.verificarReservaPropia(booking);
        return BookingResponse.from(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado) {
        Long miembroEfectivo = miembroId;
        if (currentUserService.esMember()) {
            Long propio = currentUserService.miembroIdActual().orElse(null);
            if (propio == null || (miembroId != null && !miembroId.equals(propio))) {
                currentUserService.verificarMiembroPropio(miembroId); // lanza 403
                throw new com.coworkhub.business.exception.ForbiddenException(
                        "Acceso denegado: solo puede ver sus propias reservas");
            }
            miembroEfectivo = propio;
        }

        List<Booking> base;
        if (miembroEfectivo != null) {
            base = bookingRepository.findByMemberIdWithItems(miembroEfectivo);
        } else if (estado != null) {
            base = bookingRepository.findByStatusWithItems(estado);
        } else {
            base = bookingRepository.findAllWithItems();
        }

        return base.stream()
                .filter(b -> salaId == null || b.getRoom().getId().equals(salaId))
                .filter(b -> fecha == null || b.getStartTime().toLocalDate().equals(fecha))
                .filter(b -> estado == null || b.getStatus() == estado)
                .map(BookingResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public BookingResponse agregarServicio(Long id, AddServiceRequest request) {
        Booking booking = buscar(id);
        currentUserService.verificarReservaPropia(booking);
        validarPendiente(booking);
        AdditionalService service = additionalServiceRepository.findById(request.serviceId())
                .orElseThrow(() -> new NotFoundException("El servicio adicional no existe"));

        Optional<BookingItem> existente = booking.getItems().stream()
                .filter(item -> item.getService().getId().equals(service.getId()))
                .findFirst();
        if (existente.isPresent()) {
            BookingItem item = existente.get();
            item.setQuantity(item.getQuantity() + request.quantity());
        } else {
            BookingItem item = new BookingItem();
            item.setBooking(booking);
            item.setService(service);
            item.setQuantity(request.quantity());
            item.setAppliedUnitPrice(service.getUnitPrice());
            booking.getItems().add(item);
        }
        recalcularServicios(booking);
        return BookingResponse.from(booking);
    }

    @Override
    @Transactional
    public BookingResponse quitarServicio(Long id, Long servicioId) {
        Booking booking = buscar(id);
        currentUserService.verificarReservaPropia(booking);
        validarPendiente(booking);
        BookingItem item = booking.getItems().stream()
                .filter(i -> i.getService().getId().equals(servicioId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("El servicio no esta agregado a la reserva"));
        booking.getItems().remove(item); // orphanRemoval borra la fila
        recalcularServicios(booking);
        return BookingResponse.from(booking);
    }

    @Override
    @Transactional
    public BookingResponse confirmar(Long id) {
        Booking booking = buscar(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ConflictException("Solo se puede confirmar una reserva PENDING", "RN-09");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return BookingResponse.from(booking);
    }

    @Override
    @Transactional
    public BookingResponse cancelar(Long id) {
        Booking booking = buscar(id);
        currentUserService.verificarReservaPropia(booking);
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ConflictException("Solo se puede cancelar una reserva PENDING o CONFIRMED", "RN-09");
        }
        LocalDateTime ahora = LocalDateTime.now(clock);
        if (!ahora.isBefore(booking.getStartTime())) {
            throw new ConflictException("No se puede cancelar una reserva que ya empezo", "RN-08");
        }
        Duration anticipacion = Duration.between(ahora, booking.getStartTime());
        BigDecimal cargo;
        if (anticipacion.compareTo(Duration.ofHours(24)) >= 0) {
            cargo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else if (anticipacion.compareTo(Duration.ofHours(2)) >= 0) {
            cargo = booking.getRoomCost().multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
        } else {
            throw new ConflictException("No se puede cancelar con menos de 2 horas de anticipacion", "RN-08");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationFee(cargo);
        return BookingResponse.from(booking);
    }

    @Override
    @Transactional
    public BookingResponse completar(Long id) {
        Booking booking = buscar(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ConflictException("Solo se puede completar una reserva CONFIRMED", "RN-09");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        return BookingResponse.from(booking);
    }

    // ---------- RN-01 a RN-08 ----------

    private void validarReserva(BookingRequest request, Member member, Room room) {
        // RN-04: sala activa y capacidad.
        if (!room.isActive()) {
            throw new ConflictException("La sala no esta activa", "RN-04");
        }
        if (request.attendees() > room.getCapacity()) {
            throw new ConflictException("Los asistentes superan la capacidad de la sala", "RN-04");
        }
        // RN-05: solo reserva un miembro ACTIVE.
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new ConflictException("Un miembro suspendido no puede reservar", "RN-05");
        }
        // RN-02: duracion entre 30 min y 8 h, multiplos de 30 min, mismo dia.
        Duration duracion = Duration.between(request.startTime(), request.endTime());
        long minutos = duracion.toMinutes();
        if (!request.endTime().isAfter(request.startTime())
                || minutos < 30 || minutos > 8 * 60 || minutos % 30 != 0
                || !request.startTime().toLocalDate().equals(request.endTime().toLocalDate())) {
            throw new ConflictException(
                    "La reserva debe durar entre 30 minutos y 8 horas, en multiplos de 30 minutos, y empezar y terminar el mismo dia",
                    "RN-02");
        }
        // RN-03: dentro del horario de la sede, futura y con al menos 1 h de anticipacion.
        LocalDateTime ahora = LocalDateTime.now(clock);
        if (request.startTime().isBefore(ahora.plusHours(1))) {
            throw new ConflictException("La reserva debe hacerse con al menos 1 hora de anticipacion", "RN-03");
        }
        LocalTime inicio = request.startTime().toLocalTime();
        LocalTime fin = request.endTime().toLocalTime();
        if (inicio.isBefore(room.getLocation().getOpeningTime())
                || fin.isAfter(room.getLocation().getClosingTime())) {
            throw new ConflictException("La reserva debe caer dentro del horario de la sede", "RN-03");
        }
        // RN-06: maximo de reservas activas futuras que permite el plan.
        long activas = bookingRepository.countByMemberIdAndStatusInAndStartTimeGreaterThanEqual(
                member.getId(), ESTADOS_ACTIVOS, ahora);
        if (activas >= member.getPlan().getMaxActiveBookings()) {
            throw new ConflictException("El miembro alcanzo el maximo de reservas activas de su plan", "RN-06");
        }
    }

    /** RN-07: las horas incluidas del mes no se cobran; el excedente lleva descuento. */
    private BigDecimal calcularCostoSala(BookingRequest request, Member member, Room room) {
        MembershipPlan plan = member.getPlan();
        BigDecimal duracionHoras = BigDecimal.valueOf(
                        Duration.between(request.startTime(), request.endTime()).toMinutes())
                .divide(BigDecimal.valueOf(60));

        LocalDateTime inicioMes = request.startTime().toLocalDate().withDayOfMonth(1).atStartOfDay();
        LocalDateTime finMes = inicioMes.plusMonths(1).minusNanos(1);
        BigDecimal usadasEnElMes = bookingRepository
                .findByMemberIdAndStatusInAndStartTimeBetweenOrderByStartTimeAsc(
                        member.getId(), ESTADOS_CONSUMO, inicioMes, finMes)
                .stream()
                .map(b -> BigDecimal.valueOf(Duration.between(b.getStartTime(), b.getEndTime()).toMinutes()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(60));

        BigDecimal incluidasRestantes = BigDecimal.valueOf(plan.getIncludedHoursPerMonth())
                .subtract(usadasEnElMes).max(BigDecimal.ZERO);
        BigDecimal horasExcedentes = duracionHoras.subtract(incluidasRestantes).max(BigDecimal.ZERO);
        // La tabla 2 expresa el descuento en (%): se acepta 0.20 (fraccion, formula RN-07)
        // o 20 (porcentaje); ambos equivalen a un factor de 0.80.
        BigDecimal descuento = plan.getOverageDiscount();
        BigDecimal factorDescuento = descuento.compareTo(BigDecimal.ONE) > 0
                ? descuento.divide(BigDecimal.valueOf(100))
                : descuento;
        BigDecimal factor = BigDecimal.ONE.subtract(factorDescuento);
        return horasExcedentes.multiply(room.getHourlyRate()).multiply(factor)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ---------- helpers ----------

    private void validarPendiente(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ConflictException("Los servicios solo se cambian mientras la reserva esta PENDING", "RN-10");
        }
    }

    private void recalcularServicios(Booking booking) {
        BigDecimal servicesCost = booking.getItems().stream()
                .map(item -> item.getAppliedUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        booking.setServicesCost(servicesCost);
        booking.setTotalCost(booking.getRoomCost().add(servicesCost));
    }

    private Map<Long, Integer> agruparServicios(List<BookingItemRequest> services) {
        Map<Long, Integer> agrupados = new LinkedHashMap<>();
        if (services != null) {
            for (BookingItemRequest service : services) {
                if (service == null || service.serviceId() == null || service.quantity() == null) {
                    throw new BadRequestException("Cada servicio debe indicar serviceId y cantidad validos");
                }
                agrupados.merge(service.serviceId(), service.quantity(), Integer::sum);
            }
        }
        return agrupados;
    }

    private Map<Long, AdditionalService> resolverServicios(java.util.Set<Long> ids) {
        Map<Long, AdditionalService> resueltos = new LinkedHashMap<>();
        for (AdditionalService service : additionalServiceRepository.findAllById(ids)) {
            resueltos.put(service.getId(), service);
        }
        if (resueltos.size() != ids.size()) {
            throw new NotFoundException("Alguno de los servicios adicionales indicados no existe");
        }
        return resueltos;
    }

    private Booking buscar(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("La reserva no existe"));
    }
}
