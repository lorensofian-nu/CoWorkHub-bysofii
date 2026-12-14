package com.coworkhub.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales de acceso", example = "{\"username\":\"ana\",\"password\":\"ana123\"}")
public record LoginRequest(
        @Schema(example = "ana") @NotBlank(message = "El usuario es obligatorio") String username,
        @Schema(example = "ana123") @NotBlank(message = "La contrasena es obligatoria") String password
) {
}
