package com.neodev.payments_orders.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Hola Mundo: DTO para crear una nueva orden de pago.
 *
 * Responsabilidad: Validar y transportar datos de entrada para crear órdenes.
 * Relación: Usado por PaymentOrderController para recibir peticiones POST.
 * Por qué existe: Separa la representación de entrada de la entidad de dominio.
 */
public record CreateOrderRequest(
        @NotBlank(message = "La descripción es obligatoria")
        String description,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
        BigDecimal amount,

        @NotBlank(message = "El beneficiario es obligatorio")
        String beneficiary
) {
}

