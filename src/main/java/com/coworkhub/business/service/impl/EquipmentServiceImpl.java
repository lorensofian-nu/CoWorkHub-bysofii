package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.EquipmentService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.EquipmentRequest;
import com.coworkhub.presentation.dto.EquipmentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RoomRepository roomRepository;

    public EquipmentServiceImpl(EquipmentRepository equipmentRepository, RoomRepository roomRepository) {
        this.equipmentRepository = equipmentRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentResponse> listar() {
        return equipmentRepository.findAllByOrderByNameAsc().stream().map(EquipmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipmentResponse obtenerPorId(Long id) {
        return EquipmentResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public EquipmentResponse crear(EquipmentRequest request) {
        String nombre = request.name().trim();
        if (equipmentRepository.existsByNameIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un equipamiento con ese nombre", "RN-11");
        }
        Equipment equipment = new Equipment(nombre);
        return EquipmentResponse.from(equipmentRepository.save(equipment));
    }

    @Override
    @Transactional
    public EquipmentResponse actualizar(Long id, EquipmentRequest request) {
        Equipment equipment = buscar(id);
        String nombre = request.name().trim();
        if (equipmentRepository.existsByNameIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe un equipamiento con ese nombre", "RN-11");
        }
        equipment.setName(nombre);
        return EquipmentResponse.from(equipment);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (roomRepository.existsByEquipmentId(id)) {
            throw new ConflictException("No se puede eliminar equipamiento en uso por una sala", "RN-12");
        }
        equipmentRepository.deleteById(id);
    }

    private Equipment buscar(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El equipamiento no existe"));
    }
}
