package com.biblioteca.controller;

import com.biblioteca.service.exception.LibroNoDisponibleException;
import com.biblioteca.service.exception.LimitePrestamosException;
import com.biblioteca.service.exception.RecursoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones.
 *
 * @RestControllerAdvice → intercepta excepciones de TODOS los controladores.
 * Sin esto, cada controlador necesitaría su propio try/catch.
 *
 * ProblemDetail → estándar RFC 7807 para respuestas de error HTTP.
 * Spring Boot 3 lo incluye nativamente.
 *
 * Flujo: excepción lanzada en servicio
 *   → no atrapada en controlador
 *   → capturada aquí
 *   → convertida en respuesta JSON estructurada
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 404 — recurso no encontrado
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNotFound(RecursoNoEncontradoException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Recurso no encontrado");
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    /**
     * 400 — errores de validación de Jakarta Validation (@Valid)
     * Spring lanza MethodArgumentNotValidException cuando un DTO no pasa las constraints.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        // Recolectamos todos los errores de campo: { "titulo": "no puede estar vacío", ... }
        Map<String, String> errores = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "inválido"
                ));

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Errores de validación en la petición");
        pd.setTitle("Datos de entrada inválidos");
        pd.setProperty("errores", errores);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    /**
     * 409 — conflicto: libro no disponible
     */
    @ExceptionHandler(LibroNoDisponibleException.class)
    public ProblemDetail handleLibroNoDisponible(LibroNoDisponibleException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Libro no disponible");
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    /**
     * 422 — entidad no procesable: límite de préstamos
     */
    @ExceptionHandler(LimitePrestamosException.class)
    public ProblemDetail handleLimitePrestamos(LimitePrestamosException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        pd.setTitle("Límite de préstamos alcanzado");
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    /**
     * 500 — cualquier otra excepción no controlada
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
        pd.setTitle("Error inesperado");
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}
