package com.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad principal: Libro.
 *
 * Conceptos JPA demostrados aquí:
 *   @ManyToOne   → muchos libros pertenecen a un autor (FK en esta tabla)
 *   @Enumerated  → persiste el enum como String en la BD (no número ordinal)
 *   @Column      → restricciones a nivel de BD (unique para ISBN)
 *   @Table(indexes) → índices para acelerar búsquedas frecuentes
 */
@Entity
@Table(
    name = "libros",
    indexes = {
        // Índice en titulo para búsquedas de texto rápidas
        @Index(name = "idx_libro_titulo", columnList = "titulo"),
        // Índice en autor_id para JOINs eficientes
        @Index(name = "idx_libro_autor", columnList = "autor_id"),
        // Índice en genero para filtros por categoría
        @Index(name = "idx_libro_genero", columnList = "genero")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String titulo;

    /**
     * ISBN: único en toda la tabla.
     * El índice único garantiza integridad a nivel de BD,
     * no solo a nivel de aplicación.
     */
    @Column(unique = true, length = 20)
    private String isbn;

    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    @Column(precision = 10, scale = 2)
    private BigDecimal precio;

    /**
     * @Enumerated(STRING) → guarda "FICCION", "CIENCIA", etc. en la BD.
     * Si usaras ORDINAL guardaría 0, 1, 2... — peligroso si reordenas el enum.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Genero genero;

    @Column(length = 2000)
    private String descripcion;

    @Column(name = "disponible_prestamo")
    @Builder.Default
    private Boolean disponiblePrestamo = true;

    /**
     * Relación ManyToOne: muchos libros → un autor.
     * La columna FK "autor_id" vive en la tabla "libros".
     *
     * fetch = LAZY → el autor NO se carga automáticamente al buscar un libro.
     * Para cargarlo: usar JOIN FETCH en la query o acceder a libro.getAutor().
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    private Autor autor;

    // ── Relación con Prestamo ──────────────────────────────────────────────────
    // Un libro puede tener muchos préstamos históricos (uno activo a la vez)
    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<Prestamo> prestamos = new java.util.ArrayList<>();
}
