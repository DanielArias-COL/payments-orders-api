package com.neodev.payments_orders.exception;

/**
 * Hola Mundo: Excepción para errores de integración externa.
 *
 * Responsabilidad: Indicar fallos al comunicarse con sistemas externos.
 * Relación: Lanzada por ExternalNotificationService, capturada por GlobalExceptionHandler.
 * Por qué existe: Separa errores de integración de otros errores del sistema.
 */
public class ExternalIntegrationException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public ExternalIntegrationException(String message) {
        super(message);
        this.statusCode = 0;
        this.responseBody = null;
    }

    public ExternalIntegrationException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public ExternalIntegrationException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.responseBody = null;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}

