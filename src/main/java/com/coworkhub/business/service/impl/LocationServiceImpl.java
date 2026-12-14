package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BadRequestException;
import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.LocationService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.LocationRequest;
import com.coworkhub.presentation.dto.LocationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;

    public LocationServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocationResponse> listar() {
        return locationRepository.findAllByOrderByNameAsc().stream().map(LocationResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LocationResponse obtenerPorId(Long id) {
        return LocationResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public LocationResponse crear(LocationRequest request) {
        validarHorario(request);
        Location location = new Location();
        aplicar(request, location);
        return LocationResponse.from(locationRepository.save(location));
    }

    @Override
    @Transactional
    public LocationResponse actualizar(Long id, LocationRequest request) {
        validarHorario(request);
        Location location = buscar(id);
        aplicar(request, location);
        return LocationResponse.from(location);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (roomRepository.countByLocationId(id) > 0) {
            throw new ConflictException("No se puede eliminar una sede que tiene salas", "RN-12");
        }
        locationRepository.deleteById(id);
    }

    private void validarHorario(LocationRequest request) {
        if (request.openingTime() != null && request.closingTime() != null
                && !request.openingTime().isBefore(request.closingTime())) {
            throw new BadRequestException("La hora de apertura debe ser anterior a la de cierre");
        }
    }

    private void aplicar(LocationRequest request, Location location) {
        location.setName(request.name().trim());
        location.setCity(request.city().trim());
        location.setAddress(request.address().trim());
        location.setOpeningTime(request.openingTime());
        location.setClosingTime(request.closingTime());
    }

    private Location buscar(Long id) {
        return Optional.ofNullable(id)
                .flatMap(locationRepository::findById)
                .orElseThrow(() -> new NotFoundException("La sede no existe"));
    }
}
