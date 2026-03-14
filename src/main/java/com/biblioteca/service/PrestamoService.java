package com.biblioteca.service;

import com.biblioteca.dto.request.PrestamoRequest;
import com.biblioteca.dto.response.PrestamoResponse;
import com.biblioteca.model.*;
import com.biblioteca.model.Prestamo.EstadoPrestamo;
import com.biblioteca.repository.*;
import com.biblioteca.service.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Servicio de préstamos — el más importante de la Fase 2.
 * Demuestra @Transactional en operaciones que involucran múltiples entidades.
 *
 * ATOMICIDAD: crear un préstamo requiere:
 *   1. Verificar libro disponible
 *   2. Verificar límite del usuario
 *   3. Marcar libro como no disponible
 *   4. Crear el registro de préstamo
 *
 * Si cualquier paso falla → rollback de todos. Sin @Transactional,
 * podrías marcar el libro como no disponible y luego fallar al crear
 * el préstamo, dejando la BD en estado inconsistente.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository    libroRepository;
    private final UsuarioRepository  usuarioRepository;

    @Transactional  // TODA la operación es atómica
    public PrestamoResponse crear(PrestamoRequest request) {
        Libro libro = libroRepository.findById(request.getLibroId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro", request.getLibroId()));

        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", request.getUsuarioId()));

        // Reglas de negocio — si fallan, el @Transactional hace rollback
        if (!libro.getDisponiblePrestamo()) {
            throw new LibroNoDisponibleException(libro.getId());
        }

        if (!usuario.puedeTomarPrestamo()) {
            throw new LimitePrestamosException(usuario.getId(), usuario.getMaxPrestamos());
        }

        // Marcar como no disponible
        libro.setDisponiblePrestamo(false);
        libroRepository.save(libro);

        // Crear préstamo
        Prestamo prestamo = Prestamo.builder()
                .libro(libro)
                .usuario(usuario)
                .fechaPrestamo(LocalDate.now())
                .fechaDevolucionEsperada(LocalDate.now().plusDays(14))
                .estado(EstadoPrestamo.ACTIVO)
                .build();

        return toResponse(prestamoRepository.save(prestamo));
    }

    @Transactional
    public PrestamoResponse devolver(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", prestamoId));

        // devolver() encapsula la lógica en la entidad (Rich Domain Model)
        prestamo.devolver();
        return toResponse(prestamoRepository.save(prestamo));
    }

    public List<PrestamoResponse> listarPorUsuario(Long usuarioId, EstadoPrestamo estado) {
        return prestamoRepository.findByUsuarioIdAndEstado(usuarioId, estado)
                .stream().map(this::toResponse).toList();
    }

    public List<PrestamoResponse> listarVencidos() {
        return prestamoRepository.findVencidos(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    private PrestamoResponse toResponse(Prestamo p) {
        return PrestamoResponse.builder()
                .id(p.getId())
                .libroId(p.getLibro().getId())
                .libroTitulo(p.getLibro().getTitulo())
                .usuarioId(p.getUsuario().getId())
                .usuarioNombre(p.getUsuario().getNombre())
                .fechaPrestamo(p.getFechaPrestamo())
                .fechaDevolucionEsperada(p.getFechaDevolucionEsperada())
                .fechaDevolucionReal(p.getFechaDevolucionReal())
                .estado(p.getEstado())
                .vencido(p.estaVencido())
                .build();
    }
}
