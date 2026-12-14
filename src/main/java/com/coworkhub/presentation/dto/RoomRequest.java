package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.RoomType;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record RoomRequest(
        @NotBlank(message = "El nombre de la sala es obligatorio") String name,
        @NotNull(message = "El tipo de sala es obligatorio") RoomType type,
        @NotNull(message = "La capacidad es obligatoria") @Positive(message = "La capacidad debe ser positiva") Integer capacity,
        @NotNull(message = "La tarifa horaria es obligatoria")
        @DecimalMin(value = "0.0", inclusive = true, message = "La tarifa no puede ser negativa") BigDecimal hourlyRate,
        Boolean active,
        @NotNull(message = "La sede es obligatoria")
        @JsonAlias({"sedeId", "locationId"}) Long locationId,
        @JsonAlias({"equipamientoIds", "equipment"}) List<Long> equipmentIds
) {
}
