package com.biblioteca.controller;

import com.biblioteca.dto.request.PrestamoRequest;
import com.biblioteca.dto.response.PrestamoResponse;
import com.biblioteca.model.Prestamo.EstadoPrestamo;
import com.biblioteca.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prestamos")
@RequiredArgsConstructor
@Tag(name = "Préstamos", description = "Gestión de préstamos de libros")
public class PrestamoController {

    private final PrestamoService prestamoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un nuevo préstamo")
    public PrestamoResponse crear(@Valid @RequestBody PrestamoRequest request) {
        return prestamoService.crear(request);
    }

    @PatchMapping("/{id}/devolver")
    @Operation(summary = "Registrar devolución de un libro")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar préstamos de un usuario")
    public List<PrestamoResponse> porUsuario(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "ACTIVO") EstadoPrestamo estado) {
        return prestamoService.listarPorUsuario(usuarioId, estado);
    }

    @GetMapping("/vencidos")
    @Operation(summary = "Listar préstamos vencidos")
    public List<PrestamoResponse> vencidos() {
        return prestamoService.listarVencidos();
    }
}
