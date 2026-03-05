package com.neodev.payments_orders.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Hola Mundo: DTO para solicitud de login.
 *
 * Responsabilidad: Validar credenciales de entrada para autenticación.
 * Relación: Usado por AuthController para el endpoint de login.
 * Por qué existe: Separa la representación de entrada del modelo de dominio.
 */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser válido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password
) {
}

