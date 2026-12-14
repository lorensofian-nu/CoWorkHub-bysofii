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
