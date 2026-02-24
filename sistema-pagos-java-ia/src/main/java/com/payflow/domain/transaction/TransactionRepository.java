package com.payflow.domain.transaction;

import java.util.List;
import java.util.Optional;

/**
 * Output Port (Driven Port) — contrato de persistencia para transacciones.
 *
 * POR QUÉ los métodos de consulta incluyen senderId/recipientId:
 * En una plataforma de pagos, la consulta más frecuente es "mis transacciones".
 * Definimos las queries que el dominio necesita, sin exponer detalles JPA.
 */
public interface TransactionRepository {

    /**
     * Busca una transacción por su ID único.
     */
    Optional<Transaction> findById(TransactionId id);

    /**
     * Retorna todas las transacciones donde el usuario es emisor o receptor.
     */
    List<Transaction> findByUserId(com.payflow.domain.user.UserId userId);

    /**
     * Persiste una transacción (nueva o actualizada).
     */
    Transaction save(Transaction transaction);
}
