package com.payflow.domain.user;

import com.payflow.domain.shared.DomainException;
import com.payflow.domain.transaction.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate Root del bounded context de Users.
 *
 * POR QUÉ es un Aggregate Root: El User es la entidad principal que controla
 * el acceso a su Wallet. Nadie puede modificar la Wallet directamente — todo
 * pasa a través de los métodos del User. Esto garantiza que las invariantes
 * de negocio se cumplan siempre (ej: no debitar más del saldo).
 *
 * POR QUÉ no usamos setters: En DDD, los Aggregates exponen COMPORTAMIENTO,
 * no datos. En vez de setName(), tenemos métodos que representan acciones
 * de negocio con validaciones incluidas.
 *
 * POR QUÉ el password se maneja como String hasheado: El dominio recibe el hash
 * ya generado. El hashing real ocurre en la capa de application/infrastructure
 * porque BCrypt es una dependencia técnica, no de negocio.
 */
public class User {

    private final UserId id;
    private final Email email;
    private String fullName;
    private String passwordHash;
    private final Wallet wallet;
    private final Instant createdAt;
    private boolean active;

    /**
     * Constructor para CREAR un nuevo usuario (registro).
     */
    public User(UserId id, Email email, String fullName, String passwordHash, Money initialBalance) {
        this.id = Objects.requireNonNull(id, "UserId is required");
        this.email = Objects.requireNonNull(email, "Email is required");
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required");
        this.wallet = new Wallet(initialBalance);
        this.createdAt = Instant.now();
        this.active = true;

        setFullName(fullName);
    }

    /**
     * Constructor para RECONSTRUIR un usuario desde persistencia.
     * 
     * POR QUÉ un constructor separado: Cuando leemos de la BD, no estamos
     * "creando" un usuario — estamos reconstituyendo uno que ya existe.
     * No queremos disparar lógica de creación (como domain events) al rehidratar.
     */
    public User(UserId id, Email email, String fullName, String passwordHash,
            Wallet wallet, Instant createdAt, boolean active) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.wallet = Objects.requireNonNull(wallet);
        this.createdAt = createdAt;
        this.active = active;
    }

    // ═══════════ COMPORTAMIENTO (métodos de negocio) ═══════════

    /**
     * Debita un monto de la wallet del usuario.
     * Delega al Value Object Wallet, que es quien conoce la regla de fondos
     * insuficientes.
     */
    public void debit(Money amount) {
        ensureActive();
        wallet.debit(amount);
    }

    /**
     * Acredita un monto a la wallet del usuario.
     */
    public void credit(Money amount) {
        ensureActive();
        wallet.credit(amount);
    }

    /**
     * Desactiva al usuario. Un usuario desactivado no puede operar.
     */
    public void deactivate() {
        this.active = false;
    }

    // ═══════════ CONSULTAS ═══════════

    public UserId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public Money getBalance() {
        return wallet.getBalance();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Verifica si este User es el mismo que otro por identidad (UserId).
     * 
     * POR QUÉ: En DDD, dos Entities son iguales si comparten identidad,
     * sin importar el resto de sus atributos.
     */
    public boolean isSameAs(User other) {
        return this.id.equals(other.id);
    }

    // ═══════════ INVARIANTES INTERNAS ═══════════

    private void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new DomainException("User full name cannot be empty");
        }
        if (fullName.length() > 150) {
            throw new DomainException("User full name is too long (max 150 chars)");
        }
        this.fullName = fullName.trim();
    }

    private void ensureActive() {
        if (!active) {
            throw new DomainException("Cannot operate on a deactivated user");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        User user = (User) o;
        return id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", email=" + email + ", active=" + active + "}";
    }
}
