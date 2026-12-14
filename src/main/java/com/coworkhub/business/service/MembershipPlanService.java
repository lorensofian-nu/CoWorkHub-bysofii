package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.MembershipPlanRequest;
import com.coworkhub.presentation.dto.MembershipPlanResponse;

import java.util.List;

public interface MembershipPlanService {
    List<MembershipPlanResponse> listar();
    MembershipPlanResponse obtenerPorId(Long id);
    MembershipPlanResponse crear(MembershipPlanRequest request);
    MembershipPlanResponse actualizar(Long id, MembershipPlanRequest request);
    void eliminar(Long id);
}
