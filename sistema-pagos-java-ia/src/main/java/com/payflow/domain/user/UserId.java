package com.payflow.domain.user;

import java.util.UUID;

/**
 * Value Object que representa el identificador único de un usuario.
 *
 * POR QUÉ usamos un record: Java 17 records son inmutables por naturaleza,
 * implementan equals/hashCode por valor (no por referencia), y son perfectos
 * para Value Objects en DDD. Un UserId NUNCA cambia después de ser creado.
 *
 * POR QUÉ un wrapper sobre UUID: Evita el antipatrón "Primitive Obsession".
 * Si mañana decidimos usar un formato distinto (por ej. ULID), solo cambiamos aquí.
 */
public record UserId(UUID value) {

    public UserId {
        if (value == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
    }

    /**
     * Factory method para generar un nuevo UserId aleatorio.
     */
    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }

    /**
     * Factory method para reconstruir un UserId desde String (ej: desde la BD).
     */
    public static UserId fromString(String id) {
        return new UserId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
