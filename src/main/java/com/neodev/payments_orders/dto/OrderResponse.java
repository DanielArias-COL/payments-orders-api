package com.neodev.payments_orders.dto;

import com.neodev.payments_orders.entity.OrderStatus;
import com.neodev.payments_orders.entity.PaymentOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Hola Mundo: DTO de respuesta para órdenes de pago.
 *
 * Responsabilidad: Representar la información de una orden hacia el cliente.
 * Relación: Usado por PaymentOrderController para enviar respuestas.
 * Por qué existe: Controla qué datos se exponen al frontend.
 */
public record OrderResponse(
        Long id,
        String description,
        BigDecimal amount,
        String beneficiary,
        OrderStatus status,
        String invoiceUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String createdByEmail,
        String approvedByEmail
) {
    /**
     * Convierte una entidad PaymentOrder a OrderResponse.
     */
    public static OrderResponse fromEntity(PaymentOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getDescription(),
                order.getAmount(),
                order.getBeneficiary(),
                order.getStatus(),
                order.getInvoiceUrl(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getCreatedBy() != null ? order.getCreatedBy().getEmail() : null,
                order.getApprovedBy() != null ? order.getApprovedBy().getEmail() : null
        );
    }
}

