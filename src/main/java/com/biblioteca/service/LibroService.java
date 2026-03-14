package com.biblioteca.service;

import com.biblioteca.dto.request.LibroRequest;
import com.biblioteca.dto.response.LibroResponse;
import com.biblioteca.dto.response.PageResponse;
import com.biblioteca.model.Genero;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LibroService {

    LibroResponse crear(LibroRequest request);

    LibroResponse buscarPorId(Long id);

    LibroResponse actualizar(Long id, LibroRequest request);

    void eliminar(Long id);

    PageResponse<LibroResponse> listarTodos(Pageable pageable);

    PageResponse<LibroResponse> buscarAvanzado(String query, Pageable pageable);

    PageResponse<LibroResponse> filtrarPorGenero(Genero genero, Pageable pageable);

    List<LibroResponse> listarDisponibles();
}
