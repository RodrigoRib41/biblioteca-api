package com.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Entidad Prestamo — gestión de préstamos de libros.
 *
 * Esta entidad demuestra:
 *   - Relaciones @ManyToOne a dos entidades distintas (Libro, Usuario)
 *   - @Enumerated para estado del préstamo
 *   - Lógica de negocio encapsulada en la entidad (Rich Domain Model)
 */
@Entity
@Table(name = "prestamos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_devolucion_esperada", nullable = false)
    private LocalDate fechaDevolucionEsperada;

    @Column(name = "fecha_devolucion_real")
    private LocalDate fechaDevolucionReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoPrestamo estado = EstadoPrestamo.ACTIVO;

    // ── Lógica de dominio ──────────────────────────────────────────────────────

    public boolean estaVencido() {
        return estado == EstadoPrestamo.ACTIVO
                && LocalDate.now().isAfter(fechaDevolucionEsperada);
    }

    /**
     * Registra la devolución del libro.
     * Actualiza estado y fecha, y libera el libro para nuevos préstamos.
     */
    public void devolver() {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("El préstamo no está activo");
        }
        this.fechaDevolucionReal = LocalDate.now();
        this.estado = EstadoPrestamo.DEVUELTO;
        this.libro.setDisponiblePrestamo(true);
    }

    public enum EstadoPrestamo {
        ACTIVO, DEVUELTO, VENCIDO
    }
}
