package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    List<BookingItem> findByBookingId(Long bookingId);
    Optional<BookingItem> findByBookingIdAndServiceId(Long bookingId, Long serviceId);
    boolean existsByServiceId(Long serviceId);
    void deleteByBookingId(Long bookingId);
}
