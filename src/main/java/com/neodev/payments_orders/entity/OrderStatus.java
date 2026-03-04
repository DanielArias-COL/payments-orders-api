package com.neodev.payments_orders.entity;

/**
 * Hola Mundo: Enum que representa los estados posibles de una orden de pago.
 *
 * Responsabilidad: Define las transiciones válidas del ciclo de vida de una orden.
 * Relación: Usado por PaymentOrder para controlar el estado.
 * Por qué existe: Centraliza los estados y evita strings mágicos.
 */
public enum OrderStatus {
    PENDING,
    APPROVED,
    REJECTED
}

