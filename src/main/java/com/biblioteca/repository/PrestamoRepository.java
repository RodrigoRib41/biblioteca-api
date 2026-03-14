package com.biblioteca.repository;

import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Prestamo.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

    Optional<Prestamo> findByLibroIdAndEstado(Long libroId, EstadoPrestamo estado);

    // Préstamos vencidos: activos cuya fecha esperada ya pasó
    @Query("""
           SELECT p FROM Prestamo p
           JOIN FETCH p.libro l
           JOIN FETCH p.usuario u
           WHERE p.estado = 'ACTIVO'
             AND p.fechaDevolucionEsperada < :hoy
           """)
    List<Prestamo> findVencidos(@Param("hoy") LocalDate hoy);

    boolean existsByLibroIdAndEstado(Long libroId, EstadoPrestamo estado);
}
