package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Equipment;

public record EquipmentResponse(Long id, String name) {
    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(equipment.getId(), equipment.getName());
    }
}
