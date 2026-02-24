package com.payflow.domain.user;

import java.util.regex.Pattern;

/**
 * Value Object que representa un email validado.
 *
 * POR QUÉ la validación vive AQUÍ y no en un servicio: En DDD, un Value Object
 * es responsable de su propia consistencia. Es imposible crear un Email inválido.
 * Esto se llama "Make Illegal States Unrepresentable" — si el objeto existe, es válido.
 *
 * POR QUÉ no usamos @Email de Jakarta: El dominio no puede depender de Jakarta.
 * La validación es una regla de negocio, no una concern de framework.
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
        // Normalizar a minúsculas para comparaciones consistentes
        value = value.toLowerCase().trim();
    }

    @Override
    public String toString() {
        return value;
    }
}
