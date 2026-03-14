package com.biblioteca.repository;

import com.biblioteca.model.Autor;
import com.biblioteca.model.Genero;
import com.biblioteca.model.Libro;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración del repositorio.
 *
 * @DataJpaTest → levanta SOLO la capa JPA:
 *   - Configura H2 en memoria automáticamente
 *   - Crea el schema con las entidades
 *   - Cada test se ejecuta en una transacción que se revierte al terminar
 *     (sin necesidad de limpiar datos manualmente)
 *
 * TestEntityManager → helper para insertar datos de prueba directamente
 *   sin usar el repositorio bajo prueba (evita dependencias circulares).
 *
 * @ActiveProfiles("test") → usa application-test.yml con H2.
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("LibroRepository")
class LibroRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired LibroRepository libroRepository;

    private Autor autor;

    @BeforeEach
    void setUp() {
        // Insertamos datos de prueba con TestEntityManager
        autor = em.persist(Autor.builder()
                .nombre("Robert").apellido("Martin").build());

        em.persist(Libro.builder()
                .titulo("Clean Code").isbn("978-01")
                .autor(autor).genero(Genero.TECNOLOGIA)
                .precio(new BigDecimal("39.99"))
                .disponiblePrestamo(true).build());

        em.persist(Libro.builder()
                .titulo("Clean Architecture").isbn("978-02")
                .autor(autor).genero(Genero.TECNOLOGIA)
                .precio(new BigDecimal("44.99"))
                .disponiblePrestamo(false).build());

        em.persist(Libro.builder()
                .titulo("The Pragmatic Programmer").isbn("978-03")
                .autor(autor).genero(Genero.TECNOLOGIA)
                .precio(new BigDecimal("49.99"))
                .disponiblePrestamo(true).build());

        em.flush(); // fuerza el INSERT antes del test
    }

    @Test
    @DisplayName("findByIsbn devuelve el libro correcto")
    void shouldFindByIsbn() {
        Optional<Libro> result = libroRepository.findByIsbn("978-01");

        assertThat(result).isPresent();
        assertThat(result.get().getTitulo()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("findByTituloContainingIgnoreCase filtra correctamente")
    void shouldFindByTituloContaining() {
        Page<Libro> result = libroRepository
                .findByTituloContainingIgnoreCase("clean", PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent())
                .extracting(Libro::getTitulo)
                .containsExactlyInAnyOrder("Clean Code", "Clean Architecture");
    }

    @Test
    @DisplayName("findByDisponiblePrestamoTrue devuelve solo los disponibles")
    void shouldFindOnlyAvailable() {
        List<Libro> disponibles = libroRepository.findByDisponiblePrestamoTrue();

        assertThat(disponibles).hasSize(2);
        assertThat(disponibles).allMatch(l -> l.getDisponiblePrestamo());
    }

    @Test
    @DisplayName("buscarAvanzado encuentra por título parcial")
    void shouldSearchByTitle() {
        Page<Libro> result = libroRepository
                .buscarAvanzado("pragmatic", PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitulo())
                .isEqualTo("The Pragmatic Programmer");
    }

    @Test
    @DisplayName("buscarAvanzado encuentra por nombre de autor")
    void shouldSearchByAutorNombre() {
        Page<Libro> result = libroRepository
                .buscarAvanzado("robert", PageRequest.of(0, 10));

        // Los 3 libros son del mismo autor "Robert Martin"
        assertThat(result.getTotalElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("existsByIsbn devuelve true cuando existe")
    void shouldReturnTrueWhenIsbnExists() {
        assertThat(libroRepository.existsByIsbn("978-01")).isTrue();
        assertThat(libroRepository.existsByIsbn("isbn-inexistente")).isFalse();
    }
}
