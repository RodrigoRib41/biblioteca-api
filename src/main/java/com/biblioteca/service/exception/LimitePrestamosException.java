package com.biblioteca.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class LimitePrestamosException extends RuntimeException {
    public LimitePrestamosException(Long usuarioId, int limite) {
        super("El usuario %d ha alcanzado el límite de %d préstamos activos".formatted(usuarioId, limite));
    }
}
