package com.coworkhub.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Al registrar un miembro se crea tambien su UserAccount con rol MEMBER (seccion 1). */
@Schema(description = "Alta de miembro junto con su cuenta de acceso (RF-02)",
        example = "{\"documentNumber\":\"35999888\",\"fullName\":\"Sofia Alvarez\","
                + "\"email\":\"sofia@example.com\",\"planId\":2,\"username\":\"sofia\",\"password\":\"sofia123\"}")
public record MemberRequest(
        @Schema(example = "35999888") @NotBlank(message = "El documento es obligatorio")
        @JsonAlias({"documento", "numeroDocumento"}) String documentNumber,
        @Schema(example = "Sofia Alvarez") @NotBlank(message = "El nombre completo es obligatorio")
        @JsonAlias({"nombre", "nombreCompleto"}) String fullName,
        @Schema(example = "sofia@example.com") @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser valido") String email,
        @Schema(example = "2") @NotNull(message = "El plan es obligatorio")
        @JsonAlias("planId") Long planId,
        @Schema(example = "sofia") @NotBlank(message = "El usuario es obligatorio") String username,
        @Schema(example = "sofia123") @NotBlank(message = "La contrasena es obligatoria")
        @JsonAlias("contrasena")
        @Size(min = 4, message = "La contrasena debe tener al menos 4 caracteres") String password
) {
}
