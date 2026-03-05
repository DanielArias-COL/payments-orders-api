package com.neodev.payments_orders.repository;

import com.neodev.payments_orders.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Hola Mundo: Repositorio para la entidad AppUser.
 *
 * Responsabilidad: Acceso a datos de usuarios.
 * Relación: Usado por AuthService para autenticación y validación.
 * Por qué existe: Abstrae las operaciones CRUD de usuarios.
 */
@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);
}

