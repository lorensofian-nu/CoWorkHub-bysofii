package com.coworkhub.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Al registrar un miembro se crea tambien su UserAccount con rol MEMBER (seccion 1). */
public record MemberRequest(
        @NotBlank(message = "El documento es obligatorio")
        @JsonAlias({"documento", "numeroDocumento"}) String documentNumber,
        @NotBlank(message = "El nombre completo es obligatorio")
        @JsonAlias({"nombre", "nombreCompleto"}) String fullName,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email debe ser valido") String email,
        @NotNull(message = "El plan es obligatorio")
        @JsonAlias("planId") Long planId,
        @NotBlank(message = "El usuario es obligatorio") String username,
        @NotBlank(message = "La contrasena es obligatoria")
        @JsonAlias("contrasena")
        @Size(min = 4, message = "La contrasena debe tener al menos 4 caracteres") String password
) {
}
