package com.payflow.domain.transaction;

import java.util.UUID;

/**
 * Value Object que identifica una transacción de forma única.
 * Mismo patrón que UserId — evita Primitive Obsession.
 */
public record TransactionId(UUID value) {

    public TransactionId {
        if (value == null) {
            throw new IllegalArgumentException("TransactionId cannot be null");
        }
    }

    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID());
    }

    public static TransactionId fromString(String id) {
        return new TransactionId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
