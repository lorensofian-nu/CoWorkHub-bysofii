package com.coworkhub.business.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends BusinessException {
    public NotFoundException(String mensaje) {
        super(mensaje, "NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
