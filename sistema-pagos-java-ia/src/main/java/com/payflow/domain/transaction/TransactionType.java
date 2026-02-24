package com.payflow.domain.transaction;

/**
 * Enum que categoriza el tipo de transacción.
 *
 * POR QUÉ lo definimos desde el MVP (aunque solo usamos USER_TO_USER):
 * Anticipar la expansión a comercios. Si mañana agregamos USER_TO_MERCHANT,
 * el Aggregate Transaction ya sabe cómo clasificar la operación sin
 * necesidad de refactorizar. Esto NO es sobrediseño — es un enum de 2 valores.
 */
public enum TransactionType {

    /** Transferencia entre dos usuarios registrados. */
    USER_TO_USER,

    /** Pago de un usuario a un comercio (futuro). */
    USER_TO_MERCHANT
}
