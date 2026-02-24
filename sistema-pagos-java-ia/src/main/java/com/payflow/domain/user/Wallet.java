package com.payflow.domain.user;

import com.payflow.domain.shared.InsufficientFundsException;
import com.payflow.domain.transaction.Money;

/**
 * Value Object que representa la billetera de un usuario.
 *
 * POR QUÉ es un Value Object y no una Entity separada: La wallet no tiene
 * identidad propia — siempre pertenece a un User. Si dos wallets tienen el
 * mismo saldo, son "iguales" conceptualmente. Solo existe dentro del aggregado
 * User.
 *
 * POR QUÉ no es un record: Necesitamos mutabilidad controlada internamente
 * (el saldo cambia al debitar/acreditar), pero NUNCA exponemos setters
 * públicos.
 * El User aggregate root decide cuándo modificar la Wallet.
 */
public final class Wallet {

    private Money balance;

    public Wallet(Money initialBalance) {
        if (initialBalance == null) {
            throw new IllegalArgumentException("Wallet balance cannot be null");
        }
        if (initialBalance.isNegative()) {
            throw new IllegalArgumentException("Wallet balance cannot be negative");
        }
        this.balance = initialBalance;
    }

    /**
     * Factory method para crear una wallet con saldo cero en una moneda dada.
     */
    public static Wallet withZeroBalance(Money.Currency currency) {
        return new Wallet(Money.zero(currency));
    }

    public Money getBalance() {
        return balance;
    }

    /**
     * Debita un monto de la wallet.
     *
     * POR QUÉ lanza InsufficientFundsException: Esta es una regla de negocio
     * que el dominio hace cumplir. La capa de aplicación no tiene que verificar
     * el saldo — la wallet lo protege internamente.
     */
    void debit(Money amount) {
        if (amount.isNegative() || amount.isZero()) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        if (!balance.hasSameCurrency(amount)) {
            throw new IllegalArgumentException("Currency mismatch: wallet has "
                    + balance.currency() + " but tried to debit " + amount.currency());
        }
        if (balance.isLessThan(amount)) {
            throw new InsufficientFundsException(
                    "Cannot debit " + amount + " — available balance: " + balance);
        }
        this.balance = balance.subtract(amount);
    }

    /**
     * Acredita un monto a la wallet.
     */
    void credit(Money amount) {
        if (amount.isNegative() || amount.isZero()) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        if (!balance.hasSameCurrency(amount)) {
            throw new IllegalArgumentException("Currency mismatch: wallet has "
                    + balance.currency() + " but tried to credit " + amount.currency());
        }
        this.balance = balance.add(amount);
    }

    /**
     * Verifica si la wallet tiene saldo suficiente para un monto dado.
     */
    public boolean hasSufficientFunds(Money amount) {
        return !balance.isLessThan(amount);
    }

    @Override
    public String toString() {
        return "Wallet{balance=" + balance + "}";
    }
}
