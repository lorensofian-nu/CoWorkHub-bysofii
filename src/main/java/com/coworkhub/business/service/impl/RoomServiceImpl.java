package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BadRequestException;
import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.RoomService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.RoomRequest;
import com.coworkhub.presentation.dto.RoomResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final BookingRepository bookingRepository;

    public RoomServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
                           EquipmentRepository equipmentRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> listar(Long sedeId) {
        List<Room> rooms = sedeId == null
                ? roomRepository.findAllWithEquipment()
                : roomRepository.findByLocationIdWithEquipment(sedeId);
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse obtenerPorId(Long id) {
        Room room = roomRepository.findByIdWithEquipment(id)
                .orElseThrow(() -> new NotFoundException("La sala no existe"));
        return RoomResponse.from(room);
    }

    @Override
    @Transactional
    public RoomResponse crear(RoomRequest request) {
        Location location = buscarSede(request.locationId());
        String nombre = request.name().trim();
        if (roomRepository.existsByNameIgnoreCaseAndLocationId(nombre, location.getId())) {
            throw new ConflictException("Ya existe una sala con ese nombre en la sede", "RN-11");
        }
        Room room = new Room();
        aplicar(request, room, nombre, location);
        return RoomResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse actualizar(Long id, RoomRequest request) {
        Room room = buscar(id);
        Location location = buscarSede(request.locationId());
        String nombre = request.name().trim();
        if (roomRepository.existsByNameIgnoreCaseAndLocationIdAndIdNot(nombre, location.getId(), id)) {
            throw new ConflictException("Ya existe una sala con ese nombre en la sede", "RN-11");
        }
        aplicar(request, room, nombre, location);
        return RoomResponse.from(room);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (bookingRepository.countByRoomId(id) > 0) {
            throw new ConflictException("No se puede eliminar una sala que tiene reservas", "RN-12");
        }
        roomRepository.deleteById(id);
    }

    private void aplicar(RoomRequest request, Room room, String nombre, Location location) {
        room.setName(nombre);
        room.setType(request.type());
        room.setCapacity(request.capacity());
        room.setHourlyRate(request.hourlyRate());
        room.setActive(request.active() == null || request.active());
        room.setLocation(location);
        room.getEquipment().clear();
        room.getEquipment().addAll(resolverEquipamiento(request.equipmentIds()));
    }

    private Set<Equipment> resolverEquipamiento(List<Long> equipmentIds) {
        if (equipmentIds == null || equipmentIds.isEmpty()) {
            return Set.of();
        }
        if (equipmentIds.stream().anyMatch(id -> id == null)) {
            throw new BadRequestException("Los equipamientos indicados deben ser validos");
        }
        Set<Long> distintos = new LinkedHashSet<>(equipmentIds);
        List<Equipment> encontrados = equipmentRepository.findAllById(distintos);
        if (encontrados.size() != distintos.size()) {
            throw new NotFoundException("Alguno de los equipamientos indicados no existe");
        }
        return new LinkedHashSet<>(encontrados);
    }

    private Location buscarSede(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("La sede no existe"));
    }

    private Room buscar(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("La sala no existe"));
    }
}
