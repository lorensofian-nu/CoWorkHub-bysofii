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

    // FETCH JOIN del equipamiento: los listados no disparan una consulta por sala (sin N+1, modulo 04).
    @Query("SELECT DISTINCT r FROM Room r LEFT JOIN FETCH r.equipment ORDER BY r.name")
    List<Room> findAllWithEquipment();

    @Query("SELECT DISTINCT r FROM Room r LEFT JOIN FETCH r.equipment "
            + "WHERE r.location.id = :locationId ORDER BY r.name")
    List<Room> findByLocationIdWithEquipment(@Param("locationId") Long locationId);

    @Query("SELECT DISTINCT r FROM Room r LEFT JOIN FETCH r.equipment "
            + "WHERE r.location.id = :locationId AND r.active = true ORDER BY r.name")
    List<Room> findByLocationIdAndActiveTrueWithEquipment(@Param("locationId") Long locationId);

    @Query("SELECT DISTINCT r FROM Room r LEFT JOIN FETCH r.equipment WHERE r.id = :id")
    Optional<Room> findByIdWithEquipment(@Param("id") Long id);

    /** Bloqueo pesimista de la fila de la sala: serializa reservas simultaneas (RN-01). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}
