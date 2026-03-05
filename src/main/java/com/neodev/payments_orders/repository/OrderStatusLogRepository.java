package com.neodev.payments_orders.repository;

import com.neodev.payments_orders.entity.OrderStatusLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Hola Mundo: Repositorio para la entidad OrderStatusLog.
 *
 * Responsabilidad: Acceso al historial de cambios de estado.
 * Relación: Usado para auditoría y trazabilidad de órdenes.
 * Por qué existe: Permite consultar el historial de estados de una orden.
 */
@Repository
public interface OrderStatusLogRepository extends JpaRepository<OrderStatusLog, Long> {

    List<OrderStatusLog> findByOrderIdOrderByChangedAtDesc(Long orderId);
}

