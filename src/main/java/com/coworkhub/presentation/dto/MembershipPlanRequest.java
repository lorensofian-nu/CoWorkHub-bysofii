package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MembershipPlanRequest(
        @NotBlank(message = "El nombre del plan es obligatorio") String name,
        @NotNull(message = "Las horas incluidas son obligatorias")
        @Min(value = 0, message = "Las horas incluidas no pueden ser negativas") Integer includedHoursPerMonth,
        @NotNull(message = "El descuento por exceso es obligatorio")
        @DecimalMin(value = "0.0", message = "El descuento no puede ser menor que 0")
        @DecimalMax(value = "1.0", message = "El descuento debe ser una fraccion entre 0 y 1 (ej. 0.20 = 20%)")
        BigDecimal overageDiscount,
        @NotNull(message = "El maximo de reservas activas es obligatorio")
        @Min(value = 0, message = "El maximo de reservas activas no puede ser negativo") Integer maxActiveBookings
) {
}
