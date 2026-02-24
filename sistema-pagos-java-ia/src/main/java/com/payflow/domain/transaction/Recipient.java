package com.payflow.domain.transaction;

import com.payflow.domain.user.UserId;

/**
 * Value Object que abstrae quién recibe una transacción.
 *
 * POR QUÉ una abstracción y no simplemente un UserId: Hoy el destinatario
 * siempre es un usuario, pero cuando lleguemos a pagos a comercios,
 * el destinatario podría ser un MerchantId. Este record encapsula esa
 * información de forma que el Aggregate Transaction no asuma "es siempre un
 * user".
 *
 * POR QUÉ tiene recipientType: Permite al sistema distinguir cómo procesar
 * el crédito (a un User wallet vs a una cuenta de comercio) sin conocer
 * los detalles de infraestructura.
 */
public record Recipient(
        UserId userId,
        RecipientType type) {

    public Recipient {
        if (userId == null) {
            throw new IllegalArgumentException("Recipient userId cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Recipient type cannot be null");
        }
    }

    /**
     * Factory method para crear un recipiente que es un usuario.
     */
    public static Recipient user(UserId userId) {
        return new Recipient(userId, RecipientType.USER);
    }

    public enum RecipientType {
        USER,
        MERCHANT // Futuro
    }
}
