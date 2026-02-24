package com.payflow.domain.shared;

/**
 * Excepción base del dominio.
 *
 * POR QUÉ: En Arquitectura Hexagonal, el dominio define sus propios tipos de error.
 * No usamos excepciones de Spring ni Jakarta porque el dominio no conoce frameworks.
 * Las capas externas (infrastructure) capturan estas excepciones y las traducen
 * a respuestas HTTP, logs, o lo que corresponda.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
