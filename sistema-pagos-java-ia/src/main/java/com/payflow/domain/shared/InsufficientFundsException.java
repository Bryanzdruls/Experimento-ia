package com.payflow.domain.shared;

/**
 * Excepción de dominio para fondos insuficientes.
 *
 * POR QUÉ: Esta es una regla de negocio FUNDAMENTAL. No es un error técnico,
 * es un escenario esperado que el dominio debe modelar explícitamente.
 * La capa de infraestructura la mapeará a HTTP 422 (Unprocessable Entity).
 */
public class InsufficientFundsException extends DomainException {

    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException() {
        super("Insufficient funds to complete the transaction");
    }
}
