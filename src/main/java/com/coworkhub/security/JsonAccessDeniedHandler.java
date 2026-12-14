package com.coworkhub.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;

/** 403 con el cuerpo de error unico {error, codigo, timestamp}. */
@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    private final Clock clock;

    public JsonAccessDeniedHandler(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"Acceso denegado: el usuario no tiene permiso para esta operacion\","
                + "\"codigo\":\"FORBIDDEN\",\"timestamp\":\"" + Instant.now(clock) + "\"}");
    }
}
