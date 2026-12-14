package com.coworkhub.presentation.dto;

/** RF-14: datos del usuario que inicio sesion. */
public record PerfilResponse(String username, String role, Long memberId) {
}
