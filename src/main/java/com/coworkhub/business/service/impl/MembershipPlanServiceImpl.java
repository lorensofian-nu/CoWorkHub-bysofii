package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.presentation.dto.MembershipPlanRequest;
import com.coworkhub.presentation.dto.MembershipPlanResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository, MemberRepository memberRepository) {
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> listar() {
        return planRepository.findAllByOrderByNameAsc().stream().map(MembershipPlanResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanResponse obtenerPorId(Long id) {
        return MembershipPlanResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public MembershipPlanResponse crear(MembershipPlanRequest request) {
        String nombre = request.name().trim();
        if (planRepository.existsByNameIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un plan con ese nombre", "RN-11");
        }
        MembershipPlan plan = new MembershipPlan();
        aplicar(request, plan, nombre);
        return MembershipPlanResponse.from(planRepository.save(plan));
    }

    @Override
    @Transactional
    public MembershipPlanResponse actualizar(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = buscar(id);
        String nombre = request.name().trim();
        if (planRepository.existsByNameIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe un plan con ese nombre", "RN-11");
        }
        aplicar(request, plan, nombre);
        return MembershipPlanResponse.from(plan);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (memberRepository.countByPlanId(id) > 0) {
            throw new ConflictException("No se puede eliminar un plan que tiene miembros", "RN-12");
        }
        planRepository.deleteById(id);
    }

    private void aplicar(MembershipPlanRequest request, MembershipPlan plan, String nombre) {
        plan.setName(nombre);
        plan.setIncludedHoursPerMonth(request.includedHoursPerMonth());
        plan.setOverageDiscount(request.overageDiscount());
        plan.setMaxActiveBookings(request.maxActiveBookings());
    }

    private MembershipPlan buscar(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El plan de membresia no existe"));
    }
}
