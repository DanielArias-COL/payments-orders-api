package com.neodev.payments_orders.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Hola Mundo: Entidad principal que representa una orden de pago.
 *
 * Responsabilidad: Almacena la información de una orden incluyendo estado, factura adjunta y auditoría.
 * Relación: Referenciada por OrderStatusLog para el historial de cambios.
 * Por qué existe: Es el núcleo del sistema de gestión de órdenes de pago.
 */
@Entity
@Table(name = "payment_order")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // Datos de factura adjunta (referencia a storage)
    @Column(name = "invoice_object_key", length = 512)
    private String invoiceObjectKey;

    @Column(name = "invoice_original_filename", length = 255)
    private String invoiceOriginalFilename;

    @Column(name = "invoice_content_type", length = 120)
    private String invoiceContentType;

    // Auditoría
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by_user_id")
    private Long createdByUserId;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by_user_id")
    private Long approvedByUserId;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "rejected_by_user_id")
    private Long rejectedByUserId;

    // Flag para stored procedure de archivado
    @Column(nullable = false)
    private Boolean archived;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.archived = false;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

