package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByLocationIdOrderByNameAsc(Long locationId);

    List<Room> findByLocationIdAndActiveTrueOrderByNameAsc(Long locationId);

    boolean existsByNameIgnoreCaseAndLocationId(String name, Long locationId);

    boolean existsByNameIgnoreCaseAndLocationIdAndIdNot(String name, Long locationId, Long id);

    boolean existsByEquipmentId(Long equipmentId);

    long countByLocationId(Long locationId);

    /** Bloqueo pesimista de la fila de la sala: serializa reservas simultaneas (RN-01). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}
