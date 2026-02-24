package com.payflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación PayFlow.
 *
 * Spring Boot escanea este paquete y todos sus sub-paquetes para encontrar
 * beans (@Component, @Service, @Repository, @Configuration, etc.)
 */
@SpringBootApplication
public class PayflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayflowApplication.class, args);
    }
}
