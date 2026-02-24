package com.payflow.domain.transaction;

import com.payflow.domain.shared.DomainException;
import com.payflow.domain.transaction.events.TransactionCompleted;
import com.payflow.domain.transaction.events.TransactionInitiated;
import com.payflow.domain.user.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate Root del bounded context de Transactions.
 *
 * POR QUÉ es un Aggregate Root: La Transaction es la unidad atómica de
 * consistencia para una operación de pago. Controla el ciclo de vida completo
 * (PENDING → COMPLETED | FAILED) y nadie puede modificar su estado
 * directamente.
 *
 * POR QUÉ acumula Domain Events: Los eventos se recolectan durante la operación
 * y se publican DESPUÉS de persistir el Aggregate. Esto evita publicar eventos
 * de algo que no se guardó (side-effects inconsistentes).
 *
 * POR QUÉ los métodos de mutación son explícitos: No hay setStatus(). En su
 * lugar,
 * complete() y fail() representan transiciones de negocio con validaciones.
 */
public class Transaction {

    private final TransactionId id;
    private final UserId senderId;
    private final Recipient recipient;
    private final Money amount;
    private final TransactionType type;
    private TransactionStatus status;
    private String failureReason;
    private final Instant createdAt;
    private Instant completedAt;

    // Domain events acumulados durante la vida del aggregate
    private final List<Object> domainEvents = new ArrayList<>();

    /**
     * Constructor para CREAR una nueva transacción.
     * Dispara el evento TransactionInitiated.
     */
    public Transaction(TransactionId id, UserId senderId, Recipient recipient,
            Money amount, TransactionType type) {
        this.id = Objects.requireNonNull(id, "TransactionId is required");
        this.senderId = Objects.requireNonNull(senderId, "SenderId is required");
        this.recipient = Objects.requireNonNull(recipient, "Recipient is required");
        this.amount = Objects.requireNonNull(amount, "Amount is required");
        this.type = Objects.requireNonNull(type, "TransactionType is required");
        this.status = TransactionStatus.PENDING;
        this.createdAt = Instant.now();

        // Validaciones de negocio
        if (amount.isNegative() || amount.isZero()) {
            throw new DomainException("Transaction amount must be positive");
        }
        if (senderId.equals(recipient.userId())) {
            throw new DomainException("Cannot transfer money to yourself");
        }

        // Registrar evento de dominio
        domainEvents.add(new TransactionInitiated(
                id, senderId, recipient.userId(), amount, type, Instant.now()));
    }

    /**
     * Constructor para RECONSTRUIR desde persistencia.
     * No dispara eventos ni valida reglas (el estado ya fue validado al crearse).
     */
    public Transaction(TransactionId id, UserId senderId, Recipient recipient,
            Money amount, TransactionType type, TransactionStatus status,
            String failureReason, Instant createdAt, Instant completedAt) {
        this.id = id;
        this.senderId = senderId;
        this.recipient = recipient;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    // ═══════════ TRANSICIONES DE ESTADO (Comportamiento) ═══════════

    /**
     * Marca la transacción como completada exitosamente.
     *
     * POR QUÉ validamos el estado actual: Una transacción FINALIZADA (COMPLETED o
     * FAILED)
     * es inmutable. No se puede "re-completar" una transacción ya procesada.
     */
    public void complete() {
        ensureNotFinal();
        this.status = TransactionStatus.COMPLETED;
        this.completedAt = Instant.now();
        domainEvents.add(TransactionCompleted.success(id));
    }

    /**
     * Marca la transacción como fallida con una razón.
     */
    public void fail(String reason) {
        ensureNotFinal();
        this.status = TransactionStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = Instant.now();
        domainEvents.add(TransactionCompleted.failed(id, reason));
    }

    // ═══════════ CONSULTAS ═══════════

    public TransactionId getId() {
        return id;
    }

    public UserId getSenderId() {
        return senderId;
    }

    public Recipient getRecipient() {
        return recipient;
    }

    public Money getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public boolean isCompleted() {
        return status == TransactionStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == TransactionStatus.FAILED;
    }

    public boolean isPending() {
        return status == TransactionStatus.PENDING;
    }

    /**
     * Retorna los eventos acumulados y los limpia.
     * 
     * POR QUÉ se limpian: Los eventos se procesan una sola vez después del persist.
     * Si se leyeran dos veces, se duplicarían notificaciones, etc.
     */
    public List<Object> pullDomainEvents() {
        List<Object> events = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return events;
    }

    // ═══════════ INVARIANTES ═══════════

    private void ensureNotFinal() {
        if (status.isFinal()) {
            throw new DomainException(
                    "Transaction " + id + " is already in final state: " + status);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Transaction that = (Transaction) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", sender=" + senderId
                + ", recipient=" + recipient + ", amount=" + amount
                + ", status=" + status + "}";
    }
}
