package com.payflow.domain.transaction.events;

import com.payflow.domain.transaction.TransactionId;
import com.payflow.domain.transaction.TransactionStatus;

import java.time.Instant;

/**
 * Domain Event: Una transacción fue completada (o falló).
 *
 * POR QUÉ incluye el status: Permite distinguir si se completó exitosamente
 * (COMPLETED) o falló (FAILED). Ambos son "finalizaciones" de la transacción.
 */
public record TransactionCompleted(
        TransactionId transactionId,
        TransactionStatus finalStatus,
        String reason,
        Instant occurredAt) {
    public TransactionCompleted {
        if (transactionId == null || finalStatus == null || occurredAt == null) {
            throw new IllegalArgumentException("TransactionId, finalStatus and occurredAt must be non-null");
        }
        if (!finalStatus.isFinal()) {
            throw new IllegalArgumentException(
                    "TransactionCompleted event must have a final status, got: " + finalStatus);
        }
    }

    /**
     * Factory para completar exitosamente.
     */
    public static TransactionCompleted success(TransactionId id) {
        return new TransactionCompleted(id, TransactionStatus.COMPLETED, null, Instant.now());
    }

    /**
     * Factory para fallo.
     */
    public static TransactionCompleted failed(TransactionId id, String reason) {
        return new TransactionCompleted(id, TransactionStatus.FAILED, reason, Instant.now());
    }
}
