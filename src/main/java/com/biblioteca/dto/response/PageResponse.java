package com.biblioteca.dto.response;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper de paginación para todas las respuestas de listas.
 * Evita exponer directamente el Page<T> de Spring en el API.
 */
@Data
@Builder
public class PageResponse<T> {

    private List<T> contenido;
    private int paginaActual;
    private int totalPaginas;
    private long totalElementos;
    private int tamanioPagina;
    private boolean ultima;
    private boolean primera;

    public static <T> PageResponse<T> of(Page<T> page) {
        return PageResponse.<T>builder()
                .contenido(page.getContent())
                .paginaActual(page.getNumber())
                .totalPaginas(page.getTotalPages())
                .totalElementos(page.getTotalElements())
                .tamanioPagina(page.getSize())
                .ultima(page.isLast())
                .primera(page.isFirst())
                .build();
    }
}
