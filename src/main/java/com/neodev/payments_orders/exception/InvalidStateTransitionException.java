package com.neodev.payments_orders.exception;

/**
 * Hola Mundo: Excepción para transiciones de estado inválidas.
 *
 * Responsabilidad: Indicar que una operación viola las reglas de negocio.
 * Relación: Lanzada por PaymentOrderService, capturada por GlobalExceptionHandler.
 * Por qué existe: Enforce reglas como "solo órdenes PENDING pueden aprobarse".
 */
public class InvalidStateTransitionException extends RuntimeException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}

