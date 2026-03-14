package com.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA: mapea a la tabla "autores" en PostgreSQL.
 *
 * Anotaciones JPA clave:
 *   @Entity      → esta clase es una entidad persistente
 *   @Table       → nombre de la tabla (opcional si coincide con el nombre)
 *   @Id          → clave primaria
 *   @GeneratedValue → Hibernate genera el ID automáticamente (IDENTITY = autoincrement)
 *   @Column      → configuración de la columna (nullable, length, unique)
 *   @OneToMany   → relación uno-a-muchos con Libro
 *
 * Lombok:
 *   @Getter/@Setter → genera getters y setters en compile-time
 *   @Builder        → patrón Builder (como en Fase 1, pero sin escribirlo)
 *   @NoArgsConstructor/@AllArgsConstructor → constructores requeridos por JPA y Builder
 */
@Entity
@Table(name = "autores")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(length = 500)
    private String biografia;

    /**
     * Relación bidireccional: un Autor tiene muchos Libros.
     *
     * mappedBy = "autor" → Libro es el dueño de la relación (tiene la FK)
     * cascade = ALL      → operaciones sobre Autor se propagan a sus Libros
     * orphanRemoval      → si un Libro se quita de la lista, se borra de la BD
     * fetch = LAZY       → los libros NO se cargan hasta que se accede a la lista
     *                      (evita N+1 queries — crítico para performance)
     */
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Libro> libros = new ArrayList<>();

    // Helper para mantener la consistencia de la relación bidireccional
    public void addLibro(Libro libro) {
        libros.add(libro);
        libro.setAutor(this);
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
