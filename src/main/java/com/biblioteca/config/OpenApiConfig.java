package com.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI 3 / Swagger.
 *
 * @Configuration → clase de configuración Spring (equivalente a XML de config).
 * @Bean → método que produce un bean gestionado por Spring.
 *
 * Acceso: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Biblioteca Virtual API")
                        .description("""
                                API REST para gestión de una biblioteca virtual.
                                Proyecto práctico de la Fase 2 del Roadmap Java Backend.
                                
                                Incluye: CRUD de libros y autores, gestión de préstamos,
                                búsqueda avanzada y paginación.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Biblioteca Virtual")
                                .email("dev@biblioteca.com"))
                        .license(new License().name("MIT")));
    }
}
