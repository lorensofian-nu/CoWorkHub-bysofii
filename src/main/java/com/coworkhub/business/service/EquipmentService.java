package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.EquipmentRequest;
import com.coworkhub.presentation.dto.EquipmentResponse;

import java.util.List;

public interface EquipmentService {
    List<EquipmentResponse> listar();
    EquipmentResponse obtenerPorId(Long id);
    EquipmentResponse crear(EquipmentRequest request);
    EquipmentResponse actualizar(Long id, EquipmentRequest request);
    void eliminar(Long id);
}
