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
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LibroServiceImpl")
class LibroServiceImplTest {

    @Mock LibroRepository libroRepository;
    @Mock AutorRepository autorRepository;
    @InjectMocks LibroServiceImpl service;

    private Autor autorSample;
    private Libro libroSample;

    @BeforeEach
    void setUp() {
        autorSample = Autor.builder()
                .id(1L).nombre("Robert").apellido("Martin").build();

        libroSample = Libro.builder()
                .id(1L).titulo("Clean Code").isbn("978-0132350884")
                .autor(autorSample).genero(Genero.TECNOLOGIA)
                .precio(new BigDecimal("39.99")).disponiblePrestamo(true)
                .build();
    }

    @Nested
    @DisplayName("crear()")
    class CrearTest {

        @Test
        @DisplayName("crea el libro cuando el autor existe")
        void shouldCreateLibroWhenAutorExists() {
            // Arrange
            LibroRequest req = new LibroRequest();
            req.setTitulo("Clean Code");
            req.setAutorId(1L);
            req.setGenero(Genero.TECNOLOGIA);
            req.setPrecio(new BigDecimal("39.99"));

            when(autorRepository.findById(1L)).thenReturn(Optional.of(autorSample));
            when(libroRepository.save(any(Libro.class))).thenReturn(libroSample);

            // Act
            LibroResponse response = service.crear(req);

            // Assert — AssertJ: más expresivo que JUnit assertEquals
            assertThat(response).isNotNull();
            assertThat(response.getTitulo()).isEqualTo("Clean Code");
            assertThat(response.getAutor().getId()).isEqualTo(1L);

            verify(libroRepository).save(any(Libro.class));
        }

        @Test
        @DisplayName("lanza RecursoNoEncontradoException si el autor no existe")
        void shouldThrowWhenAutorNotFound() {
            LibroRequest req = new LibroRequest();
            req.setAutorId(99L);
            req.setTitulo("Libro");

            when(autorRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.crear(req))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("99");

            verify(libroRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscarPorId()")
    class BuscarTest {

        @Test
        @DisplayName("devuelve el libro cuando existe")
        void shouldReturnLibroWhenFound() {
            when(libroRepository.findById(1L)).thenReturn(Optional.of(libroSample));

            LibroResponse response = service.buscarPorId(1L);

            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getTitulo()).isEqualTo("Clean Code");
        }

        @Test
        @DisplayName("lanza excepción cuando no existe")
        void shouldThrowWhenNotFound() {
            when(libroRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.buscarPorId(99L))
                    .isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("listarTodos()")
    class ListarTest {

        @Test
        @DisplayName("devuelve PageResponse con libros paginados")
        void shouldReturnPageResponse() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Libro> page = new PageImpl<>(List.of(libroSample), pageable, 1);

            when(libroRepository.findAll(pageable)).thenReturn(page);

            PageResponse<LibroResponse> response = service.listarTodos(pageable);

            assertThat(response.getTotalElementos()).isEqualTo(1);
            assertThat(response.getContenido()).hasSize(1);
            assertThat(response.isPrimera()).isTrue();
        }
    }

    @Nested
    @DisplayName("eliminar()")
    class EliminarTest {

        @Test
        @DisplayName("elimina el libro cuando existe")
        void shouldDeleteWhenExists() {
            when(libroRepository.existsById(1L)).thenReturn(true);

            service.eliminar(1L);

            verify(libroRepository).deleteById(1L);
        }

        @Test
        @DisplayName("lanza excepción si no existe")
        void shouldThrowWhenNotExists() {
            when(libroRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> service.eliminar(99L))
                    .isInstanceOf(RecursoNoEncontradoException.class);

            verify(libroRepository, never()).deleteById(any());
        }
    }
}
