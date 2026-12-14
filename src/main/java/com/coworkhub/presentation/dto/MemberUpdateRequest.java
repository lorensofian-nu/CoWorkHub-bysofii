package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** PUT de miembro: actualiza nombre, email y plan (seccion 5, tabla 8). */
public record MemberUpdateRequest(
        @NotBlank(message = "El nombre completo es obligatorio") String fullName,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email debe ser valido") String email,
        @NotNull(message = "El plan es obligatorio") Long planId
) {
}
