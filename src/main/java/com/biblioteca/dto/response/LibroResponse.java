package com.biblioteca.dto.response;

import com.biblioteca.model.Genero;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class LibroResponse {
    private Long id;
    private String titulo;
    private String isbn;
    private LocalDate fechaPublicacion;
    private BigDecimal precio;
    private Genero genero;
    private String descripcion;
    private Boolean disponiblePrestamo;
    private AutorResumen autor;

    @Data
    @Builder
    public static class AutorResumen {
        private Long id;
        private String nombreCompleto;
    }
}
