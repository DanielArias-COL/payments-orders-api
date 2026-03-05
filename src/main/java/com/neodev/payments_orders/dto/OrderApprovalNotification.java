package com.neodev.payments_orders.dto;

import java.time.LocalDateTime;

/**
 * Hola Mundo: DTO para notificar aprobación de orden a sistema externo.
 *
 * Responsabilidad: Estructura del payload enviado al sistema externo.
 * Relación: Usado por ExternalNotificationService al aprobar órdenes.
 * Por qué existe: Define el contrato de datos para la integración externa.
 */
public record OrderApprovalNotification(
        Long orderId,
        String status,
        LocalDateTime approvalDate,
        String approvedByEmail,
        String beneficiary,
        String amount
) {
}

