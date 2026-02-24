package com.payflow.domain.transaction;

/**
 * Enum que modela el ciclo de vida de una transacción.
 *
 * POR QUÉ solo 3 estados: Seguimos el principio KISS. En el MVP,
 * una transacción nace PENDING, termina COMPLETED o FAILED, y no
 * puede cambiar después. Si en el futuro necesitamos CANCELLED o
 * REFUNDED, ampliamos el enum sin romper nada existente.
 */
public enum TransactionStatus {

    /** Transacción creada, pendiente de procesamiento. */
    PENDING,

    /** Transacción procesada exitosamente. Fondos transferidos. */
    COMPLETED,

    /** Transacción fallida. Fondos no se movieron. */
    FAILED;

    /**
     * Determina si la transacción ha llegado a un estado final.
     * Un estado final es INMUTABLE — no se puede revertir.
     */
    public boolean isFinal() {
        return this == COMPLETED || this == FAILED;
    }
}
