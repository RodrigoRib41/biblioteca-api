package com.biblioteca.controller;

import com.biblioteca.dto.request.LibroRequest;
import com.biblioteca.dto.response.LibroResponse;
import com.biblioteca.model.Genero;
import com.biblioteca.service.LibroService;
import com.biblioteca.service.exception.RecursoNoEncontradoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test de la capa web (Controller).
 *
 * @WebMvcTest(LibroController.class)
 *   → Levanta SOLO la capa web: controlador, filtros, Jackson.
 *   → NO levanta JPA, BD, servicios reales. Mucho más rápido que @SpringBootTest.
 *
 * MockMvc → simula peticiones HTTP sin levantar un servidor real.
 *   Puedes hacer GET, POST, PUT, DELETE y verificar status, headers y body JSON.
 *
 * @MockBean → reemplaza el servicio real con un mock de Mockito en el contexto Spring.
 */
@WebMvcTest(LibroController.class)
@DisplayName("LibroController")
class LibroControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;  // Jackson para serializar/deserializar

    @MockBean LibroService libroService;

    private LibroResponse libroResponseSample;

    @BeforeEach
    void setUp() {
        libroResponseSample = LibroResponse.builder()
                .id(1L)
                .titulo("Clean Code")
                .isbn("978-0132350884")
                .genero(Genero.TECNOLOGIA)
                .precio(new BigDecimal("39.99"))
                .disponiblePrestamo(true)
                .autor(LibroResponse.AutorResumen.builder()
                        .id(1L).nombreCompleto("Robert Martin").build())
                .build();
    }

    @Nested
    @DisplayName("GET /api/v1/libros/{id}")
    class GetByIdTest {

        @Test
        @DisplayName("devuelve 200 con el libro cuando existe")
        void shouldReturn200WhenFound() throws Exception {
            when(libroService.buscarPorId(1L)).thenReturn(libroResponseSample);

            mockMvc.perform(get("/api/v1/libros/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.titulo").value("Clean Code"))
                    .andExpect(jsonPath("$.autor.nombreCompleto").value("Robert Martin"));
        }

        @Test
        @DisplayName("devuelve 404 cuando no existe")
        void shouldReturn404WhenNotFound() throws Exception {
            when(libroService.buscarPorId(99L))
                    .thenThrow(new RecursoNoEncontradoException("Libro", 99L));

            mockMvc.perform(get("/api/v1/libros/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/v1/libros")
    class PostTest {

        @Test
        @DisplayName("devuelve 201 cuando el request es válido")
        void shouldReturn201WhenValid() throws Exception {
            LibroRequest request = new LibroRequest();
            request.setTitulo("Clean Code");
            request.setAutorId(1L);
            request.setGenero(Genero.TECNOLOGIA);
            request.setPrecio(new BigDecimal("39.99"));

            when(libroService.crear(any(LibroRequest.class))).thenReturn(libroResponseSample);

            mockMvc.perform(post("/api/v1/libros")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.titulo").value("Clean Code"));
        }

        @Test
        @DisplayName("devuelve 400 cuando el título está vacío (@Valid)")
        void shouldReturn400WhenTituloBlank() throws Exception {
            LibroRequest request = new LibroRequest();
            request.setTitulo("");   // @NotBlank fallará
            request.setAutorId(1L);

            mockMvc.perform(post("/api/v1/libros")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.titulo").exists());
        }

        @Test
        @DisplayName("devuelve 400 cuando no se envía autorId (@NotNull)")
        void shouldReturn400WhenAutorIdNull() throws Exception {
            LibroRequest request = new LibroRequest();
            request.setTitulo("Libro sin autor");
            // autorId es null → @NotNull fallará

            mockMvc.perform(post("/api/v1/libros")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/libros/{id}")
    class DeleteTest {

        @Test
        @DisplayName("devuelve 204 cuando se elimina correctamente")
        void shouldReturn204OnDelete() throws Exception {
            mockMvc.perform(delete("/api/v1/libros/1"))
                    .andExpect(status().isNoContent());
        }
    }
}
