package com.biblioteca.dto.response;

import com.biblioteca.model.Prestamo.EstadoPrestamo;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class PrestamoResponse {
    private Long id;
    private Long libroId;
    private String libroTitulo;
    private Long usuarioId;
    private String usuarioNombre;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucionEsperada;
    private LocalDate fechaDevolucionReal;
    private EstadoPrestamo estado;
    private boolean vencido;
}
