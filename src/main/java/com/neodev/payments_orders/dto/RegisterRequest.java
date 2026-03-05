package com.neodev.payments_orders.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Hola Mundo: DTO para solicitud de registro de usuario.
 *
 * Responsabilidad: Validar datos de entrada para crear nuevos usuarios.
 * Relación: Usado por AuthController para el endpoint de registro.
 * Por qué existe: Separa la validación de registro del modelo de dominio.
 */
public record RegisterRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser válido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        @NotBlank(message = "El nombre completo es obligatorio")
        String fullName,

        @NotBlank(message = "El rol es obligatorio")
        String role  // ADMIN o OPERATOR
) {
}

