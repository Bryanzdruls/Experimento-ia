package com.payflow.domain.transaction.events;

import com.payflow.domain.transaction.Money;
import com.payflow.domain.transaction.TransactionId;
import com.payflow.domain.transaction.TransactionType;
import com.payflow.domain.user.UserId;

import java.time.Instant;

/**
 * Domain Event: Una transferencia fue iniciada.
 *
 * POR QUÉ Domain Events: Los eventos de dominio capturan "algo que sucedió"
 * en el negocio. Son hechos INMUTABLES (records). Son útiles para:
 * 1. Desacoplar módulos (el módulo de notificaciones "escucha" sin acoplarse)
 * 2. Auditoría (registro de todo lo que pasó)
 * 3. Event Sourcing futuro (reconstruir estado a partir de eventos)
 *
 * POR QUÉ pasado del verbo: "TransactionInitiated" (no "InitiateTransaction").
 * Los eventos son hechos que YA ocurrieron. Son informacionales, no
 * imperativos.
 */
public record TransactionInitiated(
        TransactionId transactionId,
        UserId senderId,
        UserId recipientId,
        Money amount,
        TransactionType type,
        Instant occurredAt) {
    public TransactionInitiated {
        if (transactionId == null || senderId == null || recipientId == null
                || amount == null || type == null || occurredAt == null) {
            throw new IllegalArgumentException("All fields of TransactionInitiated must be non-null");
        }
    }
}
