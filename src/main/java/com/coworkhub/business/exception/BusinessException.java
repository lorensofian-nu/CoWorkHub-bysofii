package com.coworkhub.business.exception;

import org.springframework.http.HttpStatus;

/** Modulo 07: excepcion base de negocio con codigo (RN-xx o tipo de error) y estado HTTP. */
public class BusinessException extends RuntimeException {

    private final String codigo;
    private final HttpStatus httpStatus;

    public BusinessException(String mensaje, String codigo, HttpStatus httpStatus) {
        super(mensaje);
        this.codigo = codigo;
        this.httpStatus = httpStatus;
    }

    public String getCodigo() {
        return codigo;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
