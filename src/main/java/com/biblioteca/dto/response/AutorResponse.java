package com.biblioteca.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class AutorResponse {
    private Long id;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private LocalDate fechaNacimiento;
    private String biografia;
    private int totalLibros;
}
