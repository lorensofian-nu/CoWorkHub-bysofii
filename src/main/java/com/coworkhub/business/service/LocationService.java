package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.LocationRequest;
import com.coworkhub.presentation.dto.LocationResponse;

import java.util.List;

public interface LocationService {
    List<LocationResponse> listar();
    LocationResponse obtenerPorId(Long id);
    LocationResponse crear(LocationRequest request);
    LocationResponse actualizar(Long id, LocationRequest request);
    void eliminar(Long id);
}
