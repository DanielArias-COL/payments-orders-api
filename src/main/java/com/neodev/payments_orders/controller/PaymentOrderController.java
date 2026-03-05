package com.neodev.payments_orders.controller;

import com.neodev.payments_orders.dto.CreateOrderRequest;
import com.neodev.payments_orders.dto.OrderFilterRequest;
import com.neodev.payments_orders.dto.OrderResponse;
import com.neodev.payments_orders.entity.AppUser;
import com.neodev.payments_orders.entity.OrderStatus;
import com.neodev.payments_orders.repository.AppUserRepository;
import com.neodev.payments_orders.service.PaymentOrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Hola Mundo: Controlador REST para gestión de órdenes de pago.
 *
 * Responsabilidad: Exponer endpoints HTTP para operaciones CRUD de órdenes.
 * Relación: Usa PaymentOrderService para lógica de negocio.
 * Por qué existe: Capa de presentación que recibe y responde peticiones HTTP.
 */
@RestController
@RequestMapping("/api/orders")
public class PaymentOrderController {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrderController.class);

    private final PaymentOrderService orderService;
    private final AppUserRepository userRepository;

    public PaymentOrderController(PaymentOrderService orderService, AppUserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    /**
     * Crea una nueva orden de pago.
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/orders - Creando nueva orden");
        AppUser currentUser = getCurrentUser();
        OrderResponse response = orderService.createOrder(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista todas las órdenes de pago.
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> listOrders() {
        log.info("GET /api/orders - Listando órdenes");
        List<OrderResponse> orders = orderService.listAllOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Obtiene el detalle de una orden por ID.
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        log.info("GET /api/orders/{} - Obteniendo detalle", id);
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Filtra órdenes según criterios.
     * GET /api/orders/filter
     */
    @GetMapping("/filter")
    public ResponseEntity<List<OrderResponse>> filterOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String beneficiary,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate) {

        log.info("GET /api/orders/filter - Filtrando órdenes");

        OrderFilterRequest filter = new OrderFilterRequest(
                status, beneficiary, minAmount, maxAmount, fromDate, toDate
        );

        List<OrderResponse> orders = orderService.filterOrders(filter);
        return ResponseEntity.ok(orders);
    }

    /**
     * Aprueba una orden en estado PENDING.
     * POST /api/orders/{id}/approve
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<OrderResponse> approveOrder(@PathVariable Long id) {
        log.info("POST /api/orders/{}/approve - Aprobando orden", id);
        AppUser currentUser = getCurrentUser();
        OrderResponse response = orderService.approveOrder(id, currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Rechaza una orden en estado PENDING.
     * POST /api/orders/{id}/reject
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<OrderResponse> rejectOrder(@PathVariable Long id) {
        log.info("POST /api/orders/{}/reject - Rechazando orden", id);
        AppUser currentUser = getCurrentUser();
        OrderResponse response = orderService.rejectOrder(id, currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene el usuario autenticado del contexto de seguridad.
     */
    private AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado"));
    }
}






