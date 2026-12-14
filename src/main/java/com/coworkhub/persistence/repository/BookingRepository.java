package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByMemberIdOrderByStartTimeDesc(Long memberId);

    List<Booking> findByMemberIdAndStatusInOrderByStartTimeDesc(Long memberId, List<BookingStatus> statuses);

    List<Booking> findByMemberIdAndStatusInAndStartTimeBetweenOrderByStartTimeAsc(
            Long memberId, List<BookingStatus> statuses, LocalDateTime desde, LocalDateTime hasta);

    List<Booking> findByRoomIdAndStartTimeBetweenOrderByStartTimeAsc(Long roomId, LocalDateTime desde, LocalDateTime hasta);

    List<Booking> findByStatusOrderByStartTimeDesc(BookingStatus status);

    List<Booking> findAllByOrderByStartTimeDesc();

    long countByRoomId(Long roomId);

    long countByMemberId(Long memberId);

    long countByMemberIdAndStatusInAndStartTimeGreaterThanEqual(
            Long memberId, List<BookingStatus> statuses, LocalDateTime desde);

    // FETCH JOIN de items y servicios: listar reservas sin problema N+1 (modulo 04).
    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.service "
            + "WHERE b.id = :id")
    java.util.Optional<Booking> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.service "
            + "ORDER BY b.startTime DESC")
    List<Booking> findAllWithItems();

    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.service "
            + "WHERE b.member.id = :memberId ORDER BY b.startTime DESC")
    List<Booking> findByMemberIdWithItems(@Param("memberId") Long memberId);

    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.service "
            + "WHERE b.status = :status ORDER BY b.startTime DESC")
    List<Booking> findByStatusWithItems(@Param("status") BookingStatus status);

    /** Solapes de varias salas en una sola consulta (disponibilidad sin N+1). */
    @Query("SELECT b.room.id FROM Booking b WHERE b.room.id IN :roomIds AND b.status IN :statuses "
            + "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Long> findOccupiedRoomIds(@Param("roomIds") List<Long> roomIds,
                                   @Param("statuses") List<BookingStatus> statuses,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    /**
     * RN-01: reservas PENDING/CONFIRMED de la sala que se cruzan con el rango pedido.
     * Si una termina justo cuando empieza la otra, no se cruzan (bordes incluidos).
     */
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.status IN :statuses "
            + "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findOverlapping(@Param("roomId") Long roomId,
                                  @Param("statuses") List<BookingStatus> statuses,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);
}
