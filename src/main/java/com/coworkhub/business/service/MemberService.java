package com.coworkhub.business.service;

import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.presentation.dto.ConsumptionResponse;
import com.coworkhub.presentation.dto.MemberRequest;
import com.coworkhub.presentation.dto.MemberResponse;
import com.coworkhub.presentation.dto.MemberUpdateRequest;

import java.util.List;

public interface MemberService {
    List<MemberResponse> listar(String nombre, MemberStatus estado);
    MemberResponse obtenerPorId(Long id);
    MemberResponse crear(MemberRequest request);
    MemberResponse actualizar(Long id, MemberUpdateRequest request);
    MemberResponse suspender(Long id);
    MemberResponse activar(Long id);
    void eliminar(Long id);
    ConsumptionResponse consumo(Long id, String mes);
}
