package com.biblioteca.controller;

import com.biblioteca.dto.request.LibroRequest;
import com.biblioteca.dto.response.LibroResponse;
import com.biblioteca.dto.response.PageResponse;
import com.biblioteca.model.Genero;
import com.biblioteca.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Libros.
 *
 * @RestController = @Controller + @ResponseBody
 *   Todos los métodos devuelven JSON automáticamente (Jackson serializa).
 *
 * @RequestMapping → prefijo de ruta para todos los endpoints del controlador.
 *
 * ResponseEntity<T> → control total sobre el código HTTP de respuesta.
 *   .ok(body)       → 200 OK
 *   .created(uri)   → 201 Created
 *   .noContent()    → 204 No Content
 *
 * @Valid → activa Jakarta Validation en el @RequestBody.
 *   Si el DTO no pasa las validaciones → 400 Bad Request automático.
 *
 * Códigos HTTP usados (REST semántico):
 *   GET    → 200 OK
 *   POST   → 201 Created
 *   PUT    → 200 OK
 *   DELETE → 204 No Content
 *   Error  → 400 / 404 / 409 / 422 / 500
 */
@RestController
@RequestMapping("/api/v1/libros")
@RequiredArgsConstructor
@Tag(name = "Libros", description = "CRUD y búsqueda de libros")
public class LibroController {

    private final LibroService libroService;

    // ── POST /api/v1/libros ────────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Crear un libro",
        responses = {
            @ApiResponse(responseCode = "201", description = "Libro creado"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Autor no encontrado")
        }
    )
    public LibroResponse crear(
            @Valid @RequestBody LibroRequest request) {
        return libroService.crear(request);
    }

    // ── GET /api/v1/libros/{id} ────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Obtener libro por ID")
    public LibroResponse obtenerPorId(
            @PathVariable Long id) {
        return libroService.buscarPorId(id);
    }

    // ── PUT /api/v1/libros/{id} ────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar libro")
    public LibroResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LibroRequest request) {
        return libroService.actualizar(id, request);
    }

    // ── DELETE /api/v1/libros/{id} ────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar libro")
    public void eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
    }

    // ── GET /api/v1/libros — listado paginado ─────────────────────────────────

    @GetMapping
    @Operation(summary = "Listar todos los libros con paginación")
    public PageResponse<LibroResponse> listar(
            @Parameter(description = "Número de página (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "titulo") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return libroService.listarTodos(pageable);
    }

    // ── GET /api/v1/libros/buscar?q=... ──────────────────────────────────────

    @GetMapping("/buscar")
    @Operation(summary = "Búsqueda avanzada por título o autor")
    public PageResponse<LibroResponse> buscar(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return libroService.buscarAvanzado(q, pageable);
    }

    // ── GET /api/v1/libros/genero/{genero} ────────────────────────────────────

    @GetMapping("/genero/{genero}")
    @Operation(summary = "Filtrar libros por género")
    public PageResponse<LibroResponse> porGenero(
            @PathVariable Genero genero,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return libroService.filtrarPorGenero(genero, pageable);
    }

    // ── GET /api/v1/libros/disponibles ────────────────────────────────────────

    @GetMapping("/disponibles")
    @Operation(summary = "Listar libros disponibles para préstamo")
    public List<LibroResponse> disponibles() {
        return libroService.listarDisponibles();
    }
}
