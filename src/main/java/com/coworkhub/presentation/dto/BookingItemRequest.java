package com.coworkhub.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingItemRequest(
        @NotNull(message = "El servicio es obligatorio")
        @JsonAlias("servicioId") Long serviceId,
        @NotNull(message = "La cantidad es obligatoria")
        @JsonAlias("cantidad")
        @Positive(message = "La cantidad debe ser positiva") Integer quantity
) {
}
