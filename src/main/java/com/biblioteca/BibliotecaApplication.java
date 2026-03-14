package com.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación Spring Boot.
 *
 * @SpringBootApplication es un atajo para tres anotaciones:
 *   - @Configuration         → esta clase puede definir beans
 *   - @EnableAutoConfiguration → Spring configura automáticamente
 *                                JPA, Jackson, Tomcat, etc.
 *   - @ComponentScan          → escanea com.biblioteca y sus subpaquetes
 *                                buscando @Service, @Repository, @Controller
 */
@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
