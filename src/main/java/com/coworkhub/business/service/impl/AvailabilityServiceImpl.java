package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BadRequestException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.AvailabilityService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.RoomResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private static final List<BookingStatus> ESTADOS_ACTIVOS =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;

    public AvailabilityServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository,
                                   BookingRepository bookingRepository, EquipmentRepository equipmentRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> buscarSalasLibres(Long sedeId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                                                Integer capacidadMinima, List<Long> equipamientoIds) {
        Location sede = locationRepository.findById(sedeId)
                .orElseThrow(() -> new NotFoundException("La sede no existe"));
        if (!horaFin.isAfter(horaInicio)) {
            throw new BadRequestException("La hora de fin debe ser posterior a la de inicio");
        }
        // Fuera del horario de la sede no hay salas disponibles.
        if (horaInicio.isBefore(sede.getOpeningTime()) || horaFin.isAfter(sede.getClosingTime())) {
            return List.of();
        }
        if (equipamientoIds != null && !equipamientoIds.isEmpty()
                && equipmentRepository.findAllById(equipamientoIds).size() != Set.copyOf(equipamientoIds).size()) {
            throw new NotFoundException("Alguno de los equipamientos indicados no existe");
        }
        Set<Long> equipamientoRequerido = equipamientoIds == null ? Set.of() : Set.copyOf(equipamientoIds);

        List<Room> candidatas = roomRepository.findByLocationIdAndActiveTrueWithEquipment(sedeId);
        // Una sola consulta de solapes para todas las salas candidatas (sin N+1).
        Set<Long> ocupadas = candidatas.isEmpty() ? Set.of()
                : Set.copyOf(bookingRepository.findOccupiedRoomIds(
                        candidatas.stream().map(Room::getId).toList(), ESTADOS_ACTIVOS,
                        fecha.atTime(horaInicio), fecha.atTime(horaFin)));

        return candidatas.stream()
                .filter(room -> capacidadMinima == null || room.getCapacity() >= capacidadMinima)
                .filter(room -> {
                    Set<Long> tiene = room.getEquipment().stream().map(e -> e.getId()).collect(Collectors.toSet());
                    return tiene.containsAll(equipamientoRequerido);
                })
                .filter(room -> !ocupadas.contains(room.getId()))
                .map(RoomResponse::from)
                .toList();
    }
}
