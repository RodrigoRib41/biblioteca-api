package com.biblioteca.dto.request;

import com.biblioteca.model.Genero;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de Request para crear/actualizar un Libro.
 *
 * ¿Por qué DTOs y no exponer la Entity directamente?
 * 1. Seguridad: evitas que el cliente modifique campos como "id" o relaciones internas.
 * 2. Evolución: puedes cambiar la Entity sin romper el contrato del API.
 * 3. Validación: las constraints viven aquí, no en la Entity de dominio.
 *
 * Jakarta Validation:
 *   @NotBlank  → no null, no vacío, no solo espacios
 *   @NotNull   → no null
 *   @Size      → longitud mínima/máxima
 *   @Positive  → número > 0
 *   @Pattern   → expresión regular
 *   @Past      → fecha en el pasado
 */
@Data  // Lombok: genera getters, setters, equals, hashCode, toString
public class LibroRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 255, message = "El título no puede superar 255 caracteres")
    private String titulo;

    @Pattern(
        regexp = "^(?:ISBN(?:-13)?:? )?(?=[0-9]{13}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$).*",
        message = "Formato de ISBN no válido"
    )
    private String isbn;

    @NotNull(message = "El id del autor es obligatorio")
    @Positive(message = "El id del autor debe ser positivo")
    private Long autorId;

    @Past(message = "La fecha de publicación debe ser en el pasado")
    private LocalDate fechaPublicacion;

    @DecimalMin(value = "0.0", inclusive = true, message = "El precio no puede ser negativo")
    private BigDecimal precio;

    private Genero genero;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;
}
