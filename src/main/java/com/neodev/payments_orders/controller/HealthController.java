package com.neodev.payments_orders.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Hola Mundo: Controller de prueba para verificar que la aplicación funciona.
 *
 * Responsabilidad: Endpoint de health check para validar conectividad.
 * Relación: Será eliminado o movido a un ActuatorConfig en producción.
 * Por qué existe: Permite probar rápidamente que el backend está corriendo.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "message", "Payments Orders API is running"
        ));
    }
}

