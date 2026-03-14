package com.biblioteca.service;

import com.biblioteca.dto.request.LibroRequest;
import com.biblioteca.dto.response.LibroResponse;
import com.biblioteca.dto.response.PageResponse;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Genero;
import com.biblioteca.model.Libro;
import com.biblioteca.repository.AutorRepository;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.service.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de libros.
 *
 * Anotaciones clave:
 *
 * @Service → registra este bean en el contenedor Spring.
 *   Equivalente a @Component pero semánticamente indica "capa de servicio".
 *
 * @RequiredArgsConstructor (Lombok) → genera un constructor con todos los
 *   campos final. Spring lo usa para inyección de dependencias.
 *   Es la forma moderna de hacer @Autowired sin anotar el constructor.
 *
 * @Transactional → gestión declarativa de transacciones.
 *   - En métodos de escritura (crear, actualizar, eliminar): abre transacción,
 *     ejecuta, hace commit. Si hay excepción → rollback automático.
 *   - En métodos de lectura: @Transactional(readOnly = true) → Hibernate
 *     optimiza el contexto de persistencia (no hace dirty checking).
 *
 * Convención: ponemos @Transactional(readOnly = true) a nivel de clase y
 * sobreescribimos con @Transactional en los métodos de escritura.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)  // lectura por defecto para toda la clase
public class LibroServiceImpl implements LibroService {

    // Inyección por constructor (DIP de Fase 1 — ahora Spring lo gestiona)
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    // ── ESCRITURA (@Transactional sobrescribe readOnly=true) ──────────────────

    @Override
    @Transactional  // escritura → abre transacción con commit/rollback
    public LibroResponse crear(LibroRequest request) {
        // 1. Validar que el autor existe
        Autor autor = autorRepository.findById(request.getAutorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Autor", request.getAutorId()));

        // 2. Construir entidad con Builder (Lombok)
        Libro libro = Libro.builder()
                .titulo(request.getTitulo())
                .isbn(request.getIsbn())
                .autor(autor)
                .fechaPublicacion(request.getFechaPublicacion())
                .precio(request.getPrecio())
                .genero(request.getGenero())
                .descripcion(request.getDescripcion())
                .disponiblePrestamo(true)
                .build();

        // 3. Persistir — Hibernate genera el INSERT
        Libro guardado = libroRepository.save(libro);

        // 4. Mapear a DTO de respuesta (nunca devolver la Entity directamente)
        return toResponse(guardado);
    }

    @Override
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = findLibroById(id);
        Autor autor = autorRepository.findById(request.getAutorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Autor", request.getAutorId()));

        // Actualización parcial: solo los campos del request
        libro.setTitulo(request.getTitulo());
        libro.setIsbn(request.getIsbn());
        libro.setAutor(autor);
        libro.setFechaPublicacion(request.getFechaPublicacion());
        libro.setPrecio(request.getPrecio());
        libro.setGenero(request.getGenero());
        libro.setDescripcion(request.getDescripcion());

        // No hace falta llamar a save() — dentro de una transacción,
        // Hibernate detecta los cambios automáticamente (dirty checking)
        // y genera el UPDATE al hacer commit.
        return toResponse(libro);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!libroRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Libro", id);
        }
        libroRepository.deleteById(id);
    }

    // ── LECTURA (readOnly = true por defecto de clase) ────────────────────────

    @Override
    public LibroResponse buscarPorId(Long id) {
        return toResponse(findLibroById(id));
    }

    @Override
    public PageResponse<LibroResponse> listarTodos(Pageable pageable) {
        Page<LibroResponse> page = libroRepository.findAll(pageable)
                .map(this::toResponse);   // .map() transforma cada elemento del Page
        return PageResponse.of(page);
    }

    @Override
    public PageResponse<LibroResponse> buscarAvanzado(String query, Pageable pageable) {
        Page<LibroResponse> page = libroRepository.buscarAvanzado(query, pageable)
                .map(this::toResponse);
        return PageResponse.of(page);
    }

    @Override
    public PageResponse<LibroResponse> filtrarPorGenero(Genero genero, Pageable pageable) {
        Page<LibroResponse> page = libroRepository.findByGenero(genero, pageable)
                .map(this::toResponse);
        return PageResponse.of(page);
    }

    @Override
    public List<LibroResponse> listarDisponibles() {
        return libroRepository.findDisponiblesConAutor().stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Helpers privados ──────────────────────────────────────────────────────

    private Libro findLibroById(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
    }

    /**
     * Mapeo Entity → DTO de respuesta.
     * En proyectos grandes esto se delega a MapStruct (genera el código).
     * Aquí lo hacemos manual para que veas cada campo explícitamente.
     */
    private LibroResponse toResponse(Libro libro) {
        return LibroResponse.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .isbn(libro.getIsbn())
                .fechaPublicacion(libro.getFechaPublicacion())
                .precio(libro.getPrecio())
                .genero(libro.getGenero())
                .descripcion(libro.getDescripcion())
                .disponiblePrestamo(libro.getDisponiblePrestamo())
                .autor(LibroResponse.AutorResumen.builder()
                        .id(libro.getAutor().getId())
                        .nombreCompleto(libro.getAutor().getNombreCompleto())
                        .build())
                .build();
    }
}
