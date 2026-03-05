package com.neodev.payments_orders.dto;

/**
 * Hola Mundo: DTO para respuesta de autenticación con JWT.
 *
 * Responsabilidad: Retornar el token JWT y datos del usuario autenticado.
 * Relación: Retornado por AuthController después de login exitoso.
 * Por qué existe: Estructura la respuesta de autenticación para el frontend.
 */
public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String email,
        String fullName,
        String role
) {
    public AuthResponse(String token, Long userId, String email, String fullName, String role) {
        this(token, "Bearer", userId, email, fullName, role);
    }
}

