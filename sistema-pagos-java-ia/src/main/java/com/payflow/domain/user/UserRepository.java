package com.payflow.domain.user;

import java.util.Optional;

/**
 * Output Port (Driven Port) — define el contrato de persistencia de usuarios.
 *
 * POR QUÉ es una interface en el dominio: Este es el corazón de la Arquitectura
 * Hexagonal. El dominio DEFINE qué operaciones necesita (findById, save, etc.)
 * pero NO sabe cómo se implementan. La implementación concreta (JPA, MongoDB,
 * in-memory) vive en infrastructure/ y se inyecta vía Spring.
 *
 * POR QUÉ un repositorio por Aggregate: En DDD, solo persistimos Aggregates
 * completos. No hay un "WalletRepository" separado — la Wallet se persiste
 * como parte del User.
 */
public interface UserRepository {

    /**
     * Busca un usuario por su identificador único.
     */
    Optional<User> findById(UserId id);

    /**
     * Busca un usuario por su email.
     * Necesario para login y validación de unicidad.
     */
    Optional<User> findByEmail(Email email);

    /**
     * Persiste un usuario (creación o actualización).
     * Retorna el usuario persistido.
     */
    User save(User user);

    /**
     * Verifica si ya existe un usuario con este email.
     */
    boolean existsByEmail(Email email);
}
