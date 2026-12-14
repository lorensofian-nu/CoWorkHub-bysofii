package com.coworkhub.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;

/** 401 con el cuerpo de error unico {error, codigo, timestamp}. */
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final Clock clock;

    public JsonAuthenticationEntryPoint(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"No autenticado: token ausente, invalido o vencido\","
                + "\"codigo\":\"UNAUTHORIZED\",\"timestamp\":\"" + Instant.now(clock) + "\"}");
    }
}
