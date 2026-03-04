package com.neodev.payments_orders.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Hola Mundo: Entidad que registra el historial de cambios de estado de una orden.
 *
 * Responsabilidad: Almacena cada transición de estado para auditoría inmutable.
 * Relación: Referencia a PaymentOrder. Poblada por trigger de PostgreSQL.
 * Por qué existe: Cumple el requisito de auditoría de estados (trigger SQL).
 */
@Entity
@Table(name = "order_status_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "old_status", length = 20)
    private String oldStatus;

    @Column(name = "new_status", nullable = false, length = 20)
    private String newStatus;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @Column(name = "changed_by_user_id")
    private Long changedByUserId;

    @PrePersist
    protected void onCreate() {
        this.changedAt = LocalDateTime.now();
    }
}

