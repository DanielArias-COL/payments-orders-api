package com.neodev.payments_orders.service;

import com.neodev.payments_orders.dto.OrderApprovalNotification;
import com.neodev.payments_orders.entity.PaymentOrder;
import com.neodev.payments_orders.exception.ExternalIntegrationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * Hola Mundo: Servicio para notificar a sistemas externos sobre aprobaciones.
 *
 * Responsabilidad: Enviar notificaciones HTTP POST cuando una orden es aprobada.
 * Relación: Llamado por PaymentOrderService al aprobar órdenes.
 * Por qué existe: Desacopla la lógica de integración externa del servicio principal.
 */
@Service
public class ExternalNotificationService {

    private static final Logger log = LoggerFactory.getLogger(ExternalNotificationService.class);

    private final RestTemplate restTemplate;

    @Value("${external.api.notification-url:https://dummyjson.com/c/90c7-c7d8-4e4d-a107}")
    private String notificationUrl;

    public ExternalNotificationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Notifica a sistema externo sobre la aprobación de una orden.
     * Maneja errores HTTP 4xx/5xx y timeouts.
     *
     * @param order Orden aprobada
     * @return true si la notificación fue exitosa, false si falló
     */
    public boolean notifyOrderApproval(PaymentOrder order) {
        log.info("Notificando aprobación de orden {} a sistema externo", order.getId());

        try {
            OrderApprovalNotification notification = buildNotification(order);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<OrderApprovalNotification> request = new HttpEntity<>(notification, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    notificationUrl,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Notificación exitosa para orden {}. Respuesta: {}",
                        order.getId(), response.getBody());
                return true;
            } else {
                log.warn("Respuesta inesperada del sistema externo: {}", response.getStatusCode());
                return false;
            }

        } catch (HttpClientErrorException e) {
            // Errores 4xx - Error del cliente
            log.error("Error 4xx al notificar orden {}: {} - {}",
                    order.getId(), e.getStatusCode(), e.getResponseBodyAsString());
            throw new ExternalIntegrationException(
                    "Error de cliente al notificar sistema externo",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );

        } catch (HttpServerErrorException e) {
            // Errores 5xx - Error del servidor
            log.error("Error 5xx al notificar orden {}: {} - {}",
                    order.getId(), e.getStatusCode(), e.getResponseBodyAsString());
            throw new ExternalIntegrationException(
                    "Error del servidor externo",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );

        } catch (ResourceAccessException e) {
            // Timeout o error de conexión
            log.error("Timeout o error de conexión al notificar orden {}: {}",
                    order.getId(), e.getMessage());
            throw new ExternalIntegrationException(
                    "Timeout o error de conexión con sistema externo: " + e.getMessage(),
                    e
            );

        } catch (Exception e) {
            // Otros errores
            log.error("Error inesperado al notificar orden {}: {}",
                    order.getId(), e.getMessage(), e);
            throw new ExternalIntegrationException(
                    "Error inesperado al notificar sistema externo: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * Notifica sin lanzar excepción (fire-and-forget con logging).
     * Útil cuando no queremos que un fallo de notificación afecte el flujo principal.
     *
     * @param order Orden aprobada
     */
    public void notifyOrderApprovalAsync(PaymentOrder order) {
        try {
            notifyOrderApproval(order);
        } catch (ExternalIntegrationException e) {
            // Solo loguear, no propagar el error
            log.warn("Fallo en notificación para orden {} (no crítico): {}",
                    order.getId(), e.getMessage());
        }
    }

    /**
     * Construye el payload de notificación.
     */
    private OrderApprovalNotification buildNotification(PaymentOrder order) {
        return new OrderApprovalNotification(
                order.getId(),
                order.getStatus().name(),
                LocalDateTime.now(),
                order.getApprovedBy() != null ? order.getApprovedBy().getEmail() : "unknown",
                order.getBeneficiary(),
                order.getAmount().toString()
        );
    }
}

