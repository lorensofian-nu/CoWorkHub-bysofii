package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record EquipmentRequest(
        @NotBlank(message = "El nombre del equipamiento es obligatorio") String name
) {
}
