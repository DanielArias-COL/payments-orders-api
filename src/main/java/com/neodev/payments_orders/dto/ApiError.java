package com.neodev.payments_orders.dto;

/**
 * Hola Mundo: DTO para respuestas de error de la API.
 *
 * Responsabilidad: Estandarizar el formato de errores hacia el cliente.
 * Relación: Usado por GlobalExceptionHandler para respuestas de error.
 * Por qué existe: Proporciona estructura consistente para manejo de errores.
 */
public record ApiError(
        int status,
        String error,
        String message,
        String path
) {
}

