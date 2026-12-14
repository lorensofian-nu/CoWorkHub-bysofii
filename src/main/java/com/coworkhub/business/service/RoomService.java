package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.RoomRequest;
import com.coworkhub.presentation.dto.RoomResponse;

import java.util.List;

public interface RoomService {
    List<RoomResponse> listar(Long sedeId);
    RoomResponse obtenerPorId(Long id);
    RoomResponse crear(RoomRequest request);
    RoomResponse actualizar(Long id, RoomRequest request);
    void eliminar(Long id);
}
