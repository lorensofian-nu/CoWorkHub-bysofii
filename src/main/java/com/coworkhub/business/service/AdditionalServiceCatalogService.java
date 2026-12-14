package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.AdditionalServiceRequest;
import com.coworkhub.presentation.dto.AdditionalServiceResponse;

import java.util.List;

/** Catalogo de servicios adicionales (no confundir con la entidad AdditionalService). */
public interface AdditionalServiceCatalogService {
    List<AdditionalServiceResponse> listar();
    AdditionalServiceResponse obtenerPorId(Long id);
    AdditionalServiceResponse crear(AdditionalServiceRequest request);
    AdditionalServiceResponse actualizar(Long id, AdditionalServiceRequest request);
    void eliminar(Long id);
}
