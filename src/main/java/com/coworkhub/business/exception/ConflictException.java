package com.coworkhub.business.exception;

import org.springframework.http.HttpStatus;

/** Violacion de una regla de negocio (RN-xx) o duplicado: responde 409. */
public class ConflictException extends BusinessException {
    public ConflictException(String mensaje, String codigo) {
        super(mensaje, codigo, HttpStatus.CONFLICT);
    }
}
