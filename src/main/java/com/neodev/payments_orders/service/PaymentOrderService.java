package com.neodev.payments_orders.service;

import com.neodev.payments_orders.dto.CreateOrderRequest;
import com.neodev.payments_orders.dto.OrderFilterRequest;
import com.neodev.payments_orders.dto.OrderResponse;
import com.neodev.payments_orders.entity.AppUser;
import com.neodev.payments_orders.entity.OrderStatus;
import com.neodev.payments_orders.entity.OrderStatusLog;
import com.neodev.payments_orders.entity.PaymentOrder;
import com.neodev.payments_orders.exception.InvalidStateTransitionException;
import com.neodev.payments_orders.exception.ResourceNotFoundException;
import com.neodev.payments_orders.repository.OrderStatusLogRepository;
import com.neodev.payments_orders.repository.PaymentOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Hola Mundo: Servicio principal para gestión de órdenes de pago.
 *
 * Responsabilidad: Implementar la lógica de negocio de órdenes.
 * Relación: Usa repositorios para persistencia, llamado por controllers.
 * Por qué existe: Centraliza reglas de negocio y transiciones de estado.
 */
@Service
@Transactional
public class PaymentOrderService {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrderService.class);

    private final PaymentOrderRepository orderRepository;
    private final OrderStatusLogRepository statusLogRepository;
    private final ExternalNotificationService notificationService;

    public PaymentOrderService(PaymentOrderRepository orderRepository,
                                OrderStatusLogRepository statusLogRepository,
                                ExternalNotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.statusLogRepository = statusLogRepository;
        this.notificationService = notificationService;
    }

    /**
     * Crea una nueva orden de pago en estado PENDING.
     */
    public OrderResponse createOrder(CreateOrderRequest request, AppUser createdBy) {
        log.info("Creando nueva orden por usuario: {}", createdBy.getEmail());

        PaymentOrder order = PaymentOrder.builder()
                .description(request.description())
                .amount(request.amount())
                .beneficiary(request.beneficiary())
                .status(OrderStatus.PENDING)
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        PaymentOrder saved = orderRepository.save(order);
        logStatusChange(saved, null, OrderStatus.PENDING, createdBy);

        log.info("Orden creada con ID: {}", saved.getId());
        return OrderResponse.fromEntity(saved);
    }

    /**
     * Lista todas las órdenes de pago.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> listAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::fromEntity)
                .toList();
    }

    /**
     * Obtiene el detalle de una orden por ID.
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        PaymentOrder order = findOrderById(id);
        return OrderResponse.fromEntity(order);
    }

    /**
     * Filtra órdenes según criterios específicos.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> filterOrders(OrderFilterRequest filter) {
        Specification<PaymentOrder> spec = buildSpecification(filter);
        return orderRepository.findAll(spec).stream()
                .map(OrderResponse::fromEntity)
                .toList();
    }

    /**
     * Aprueba una orden en estado PENDING.
     * Solo órdenes PENDING pueden ser aprobadas.
     */
    public OrderResponse approveOrder(Long orderId, AppUser approvedBy) {
        log.info("Aprobando orden {} por usuario: {}", orderId, approvedBy.getEmail());

        PaymentOrder order = findOrderById(orderId);
        validatePendingState(order, "aprobar");

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.APPROVED);
        order.setApprovedBy(approvedBy);
        order.setUpdatedAt(LocalDateTime.now());

        PaymentOrder saved = orderRepository.save(order);
        logStatusChange(saved, oldStatus, OrderStatus.APPROVED, approvedBy);

        log.info("Orden {} aprobada exitosamente", orderId);

        // Notificar sistema externo (async, no bloquea el flujo si falla)
        notificationService.notifyOrderApprovalAsync(saved);

        return OrderResponse.fromEntity(saved);
    }

    /**
     * Rechaza una orden en estado PENDING.
     * Solo órdenes PENDING pueden ser rechazadas.
     */
    public OrderResponse rejectOrder(Long orderId, AppUser rejectedBy) {
        log.info("Rechazando orden {} por usuario: {}", orderId, rejectedBy.getEmail());

        PaymentOrder order = findOrderById(orderId);
        validatePendingState(order, "rechazar");

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.REJECTED);
        order.setApprovedBy(rejectedBy); // Reutilizamos el campo para quien rechazó
        order.setUpdatedAt(LocalDateTime.now());

        PaymentOrder saved = orderRepository.save(order);
        logStatusChange(saved, oldStatus, OrderStatus.REJECTED, rejectedBy);

        log.info("Orden {} rechazada exitosamente", orderId);
        return OrderResponse.fromEntity(saved);
    }

    /**
     * Actualiza la URL de la factura de una orden.
     */
    public OrderResponse updateInvoiceUrl(Long orderId, String invoiceUrl) {
        PaymentOrder order = findOrderById(orderId);
        order.setInvoiceUrl(invoiceUrl);
        order.setUpdatedAt(LocalDateTime.now());

        PaymentOrder saved = orderRepository.save(order);
        log.info("Factura actualizada para orden {}", orderId);
        return OrderResponse.fromEntity(saved);
    }

    // =============== MÉTODOS PRIVADOS ===============

    private PaymentOrder findOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden de pago", id));
    }

    private void validatePendingState(PaymentOrder order, String action) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidStateTransitionException(
                    String.format("No se puede %s una orden en estado %s. Solo órdenes PENDING pueden modificarse.",
                            action, order.getStatus())
            );
        }
    }

    private void logStatusChange(PaymentOrder order, OrderStatus oldStatus, OrderStatus newStatus, AppUser changedBy) {
        OrderStatusLog log = OrderStatusLog.builder()
                .orderId(order.getId())
                .oldStatus(oldStatus != null ? oldStatus.name() : null)
                .newStatus(newStatus.name())
                .changedAt(LocalDateTime.now())
                .changedByUserId(changedBy.getId())
                .build();
        statusLogRepository.save(log);
    }

    private Specification<PaymentOrder> buildSpecification(OrderFilterRequest filter) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (filter.status() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), filter.status()));
            }
            if (filter.beneficiary() != null && !filter.beneficiary().isBlank()) {
                predicates = cb.and(predicates,
                    cb.like(cb.lower(root.get("beneficiary")), "%" + filter.beneficiary().toLowerCase() + "%"));
            }
            if (filter.minAmount() != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("amount"), filter.minAmount()));
            }
            if (filter.maxAmount() != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("amount"), filter.maxAmount()));
            }
            if (filter.fromDate() != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("createdAt"), filter.fromDate()));
            }
            if (filter.toDate() != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("createdAt"), filter.toDate()));
            }

            return predicates;
        };
    }
}

