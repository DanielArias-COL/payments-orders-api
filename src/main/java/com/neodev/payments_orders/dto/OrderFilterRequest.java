package com.neodev.payments_orders.dto;

import com.neodev.payments_orders.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Hola Mundo: DTO para filtrar órdenes de pago.
 *
 * Responsabilidad: Transportar criterios de búsqueda para filtrar órdenes.
 * Relación: Usado por PaymentOrderController en el endpoint de consulta.
 * Por qué existe: Permite búsquedas flexibles sin exponer la entidad.
 */
public record OrderFilterRequest(
        OrderStatus status,
        String beneficiary,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        LocalDateTime fromDate,
        LocalDateTime toDate
) {
}

