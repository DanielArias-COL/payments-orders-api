package com.neodev.payments_orders.repository;

import com.neodev.payments_orders.entity.OrderStatus;
import com.neodev.payments_orders.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Hola Mundo: Repositorio para la entidad PaymentOrder.
 *
 * Responsabilidad: Acceso a datos de órdenes de pago con filtros.
 * Relación: Usado por PaymentOrderService para operaciones CRUD.
 * Por qué existe: Abstrae consultas complejas y filtros de órdenes.
 */
@Repository
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long>, JpaSpecificationExecutor<PaymentOrder> {

    List<PaymentOrder> findByStatus(OrderStatus status);

    List<PaymentOrder> findByCreatedById(Long userId);

    List<PaymentOrder> findByStatusAndCreatedAtBefore(OrderStatus status, LocalDateTime date);
}

