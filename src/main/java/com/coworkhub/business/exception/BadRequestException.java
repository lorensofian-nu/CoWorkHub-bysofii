package com.coworkhub.business.exception;

import org.springframework.http.HttpStatus;

/** Datos con formato o rango invalido detectados en la capa de negocio: responde 400. */
public class BadRequestException extends BusinessException {
    public BadRequestException(String mensaje) {
        super(mensaje, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
    }

    public BadRequestException(String mensaje, String codigo) {
        super(mensaje, codigo, HttpStatus.BAD_REQUEST);
    }
}
