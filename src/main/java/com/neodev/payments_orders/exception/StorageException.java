package com.neodev.payments_orders.exception;

/**
 * Hola Mundo: Excepción para errores de almacenamiento de archivos.
 *
 * Responsabilidad: Indicar fallos al subir/descargar archivos.
 * Relación: Lanzada por StorageService, capturada por GlobalExceptionHandler.
 * Por qué existe: Separa errores de storage de otros errores de negocio.
 */
public class StorageException extends RuntimeException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}

