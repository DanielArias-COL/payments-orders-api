package com.neodev.payments_orders.exception;

/**
 * Hola Mundo: Excepción para recursos no encontrados.
 *
 * Responsabilidad: Indicar que un recurso solicitado no existe.
 * Relación: Capturada por GlobalExceptionHandler para retornar 404.
 * Por qué existe: Proporciona semántica clara para errores de búsqueda.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s con ID %d no encontrado", resourceName, id));
    }
}

