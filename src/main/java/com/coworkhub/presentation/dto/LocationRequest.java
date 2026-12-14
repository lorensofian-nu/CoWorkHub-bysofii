package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record LocationRequest(
        @NotBlank(message = "El nombre de la sede es obligatorio") String name,
        @NotBlank(message = "La ciudad es obligatoria") String city,
        @NotBlank(message = "La direccion es obligatoria") String address,
        @NotNull(message = "La hora de apertura es obligatoria") LocalTime openingTime,
        @NotNull(message = "La hora de cierre es obligatoria") LocalTime closingTime
) {
}
