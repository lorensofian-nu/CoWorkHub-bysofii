package com.coworkhub.presentation.dto;

import java.time.Instant;

/** Cuerpo de error unico para toda la API (seccion 5 del enunciado). */
public record ErrorResponse(String error, String codigo, Instant timestamp) {

    public static ErrorResponse of(String error, String codigo, Instant timestamp) {
        return new ErrorResponse(error, codigo, timestamp);
    }
}
