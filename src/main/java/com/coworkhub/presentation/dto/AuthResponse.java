package com.coworkhub.presentation.dto;

public record AuthResponse(String token, String username, String role, Long memberId) {
}
