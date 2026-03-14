package com.biblioteca.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LibroNoDisponibleException extends RuntimeException {
    public LibroNoDisponibleException(Long libroId) {
        super("El libro con id %d no está disponible para préstamo".formatted(libroId));
    }
}
