package com.biblioteca.repository;

import com.biblioteca.model.Genero;
import com.biblioteca.model.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Libro.
 *
 * JpaRepository<Libro, Long> te da GRATIS sin escribir una línea:
 *   save(), findById(), findAll(), deleteById(), count(), existsById()...
 *   + versiones con Pageable (paginación) y Sort (ordenación)
 *
 * DERIVED QUERIES (métodos por nombre):
 * Spring Data JPA parsea el nombre del método y genera el SQL automáticamente.
 *   findByTituloContainingIgnoreCase → WHERE LOWER(titulo) LIKE LOWER('%query%')
 *   findByGenero                     → WHERE genero = ?
 *   findByAutorId                    → WHERE autor_id = ?
 *
 * @Query → JPQL o SQL nativo para queries más complejas.
 *
 * @Repository → marca el bean para Spring. Opcional con JpaRepository
 * (Spring Data lo detecta solo), pero mejora legibilidad.
 */
@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // ── Derived Queries ────────────────────────────────────────────────────────

    Optional<Libro> findByIsbn(String isbn);

    // Page<T> → resultado paginado. Pageable lleva: número de página, tamaño, sort
    Page<Libro> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    Page<Libro> findByGenero(Genero genero, Pageable pageable);

    List<Libro> findByAutorId(Long autorId);

    List<Libro> findByDisponiblePrestamoTrue();

    boolean existsByIsbn(String isbn);

    // ── JPQL Queries ───────────────────────────────────────────────────────────

    /**
     * Búsqueda avanzada: título O nombre/apellido del autor, con paginación.
     *
     * JOIN FETCH → carga el Autor junto al Libro en una sola query.
     * Sin JOIN FETCH habría N+1 queries (una por cada libro para cargar su autor).
     *
     * JPQL usa nombres de clases y campos Java, no tablas ni columnas SQL.
     */
    @Query("""
            SELECT l FROM Libro l
            JOIN FETCH l.autor a
            WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(a.apellido) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    Page<Libro> buscarAvanzado(@Param("query") String query, Pageable pageable);

    /**
     * Estadísticas: conteo de libros por género.
     * Devuelve proyección como array de Object[]: [genero, count]
     */
    @Query("SELECT l.genero, COUNT(l) FROM Libro l GROUP BY l.genero")
    List<Object[]> countByGenero();

    /**
     * Libros disponibles para préstamo con autor cargado (evita N+1).
     */
    @Query("SELECT l FROM Libro l JOIN FETCH l.autor WHERE l.disponiblePrestamo = true")
    List<Libro> findDisponiblesConAutor();
}
