package com.neodev.payments_orders.entity;

/**
 * Hola Mundo: Enum que representa los roles de usuario en el sistema.
 *
 * Responsabilidad: Define los roles para control de acceso (RBAC).
 * Relación: Usado por AppUser y el sistema de seguridad JWT.
 * Por qué existe: ADMIN puede aprobar/rechazar, OPERATOR solo puede crear órdenes.
 */
public enum UserRole {
    ADMIN,
    OPERATOR
}

