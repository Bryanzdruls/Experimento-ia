package com.payflow.domain.transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value Object que representa una cantidad monetaria con su moneda.
 *
 * POR QUÉ BigDecimal y no double: Los tipos de punto flotante (float, double)
 * NO pueden representar valores decimales exactos. 0.1 + 0.2 =
 * 0.30000000000000004
 * en double. En sistemas financieros esto es INACEPTABLE. BigDecimal usa
 * aritmética
 * de base 10, garantizando precisión exacta.
 *
 * POR QUÉ Currency es un enum interno: Comenzamos con COP y USD. Cuando
 * necesitemos
 * agregar más monedas, solo expandimos el enum. No sobrediseñamos con un
 * Currency
 * como entidad separada hasta que el negocio lo requiera.
 *
 * POR QUÉ no es un record: Necesitamos el campo amount con scale forzado a 2
 * decimales
 * en el constructor compacto, y record no permite reasignación en el
 * constructor canónico
 * después del chequeo. Usamos una clase inmutable manual.
 */
public final class Money {

    private final BigDecimal amount;
    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    // ═══════════ FACTORY METHODS ═══════════

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money of(double amount, Currency currency) {
        return new Money(BigDecimal.valueOf(amount), currency);
    }

    public static Money of(long amount, Currency currency) {
        return new Money(BigDecimal.valueOf(amount), currency);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    // ═══════════ OPERACIONES ARITMÉTICAS ═══════════

    public Money add(Money other) {
        ensureSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        ensureSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    // ═══════════ COMPARACIONES ═══════════

    public boolean isNegative() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isLessThan(Money other) {
        ensureSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isGreaterThan(Money other) {
        ensureSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean hasSameCurrency(Money other) {
        return this.currency == other.currency;
    }

    // ═══════════ GETTERS ═══════════

    public BigDecimal amount() {
        return amount;
    }

    public Currency currency() {
        return currency;
    }

    // ═══════════ INVARIANTES ═══════════

    private void ensureSameCurrency(Money other) {
        if (this.currency != other.currency) {
            throw new IllegalArgumentException(
                    "Cannot operate on different currencies: " + this.currency + " vs " + other.currency);
        }
    }

    // ═══════════ MONEY CURRENCY ENUM ═══════════

    /**
     * Monedas soportadas por la plataforma.
     * Preparado para expansión sin romper el dominio existente.
     */
    public enum Currency {
        COP("Colombian Peso", "COP"),
        USD("US Dollar", "USD"),
        EUR("Euro", "EUR");

        private final String displayName;
        private final String code;

        Currency(String displayName, String code) {
            this.displayName = displayName;
            this.code = code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getCode() {
            return code;
        }
    }

    // ═══════════ EQUALS / HASHCODE / TOSTRING ═══════════

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 && currency == money.currency;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return currency.code + " " + amount.toPlainString();
    }
}
