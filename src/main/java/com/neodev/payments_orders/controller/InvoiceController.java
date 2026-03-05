package com.neodev.payments_orders.controller;

import com.neodev.payments_orders.dto.OrderResponse;
import com.neodev.payments_orders.service.PaymentOrderService;
import com.neodev.payments_orders.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Hola Mundo: Controlador para gestión de facturas adjuntas.
 *
 * Responsabilidad: Manejar upload y descarga de archivos de facturas.
 * Relación: Usa StorageService para almacenamiento y PaymentOrderService para actualizar orden.
 * Por qué existe: Separa la lógica de archivos del CRUD principal de órdenes.
 */
@RestController
@RequestMapping("/api/orders")
public class InvoiceController {

    private static final Logger log = LoggerFactory.getLogger(InvoiceController.class);

    private final StorageService storageService;
    private final PaymentOrderService orderService;

    public InvoiceController(StorageService storageService, PaymentOrderService orderService) {
        this.storageService = storageService;
        this.orderService = orderService;
    }

    /**
     * Sube una factura (imagen o PDF) para una orden específica.
     * POST /api/orders/{id}/invoice
     */
    @PostMapping("/{id}/invoice")
    public ResponseEntity<OrderResponse> uploadInvoice(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        log.info("POST /api/orders/{}/invoice - Subiendo factura: {}", id, file.getOriginalFilename());

        // Validar tipo de archivo
        validateFileType(file);

        // Subir archivo al storage
        String fileUrl = storageService.uploadFile(file, id);

        // Actualizar la orden con la URL del archivo
        OrderResponse response = orderService.updateInvoiceUrl(id, fileUrl);

        return ResponseEntity.ok(response);
    }

    /**
     * Descarga la factura de una orden.
     * GET /api/orders/{id}/invoice
     */
    @GetMapping("/{id}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id) {
        log.info("GET /api/orders/{}/invoice - Descargando factura", id);
        return storageService.downloadFile(id);
    }

    /**
     * Valida que el archivo sea una imagen o PDF.
     */
    private void validateFileType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null ||
            (!contentType.startsWith("image/") && !contentType.equals("application/pdf"))) {
            throw new IllegalArgumentException("Solo se permiten imágenes (JPG, PNG) o archivos PDF");
        }

        // Validar tamaño máximo (10MB)
        long maxSize = 10 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("El archivo no debe superar los 10MB");
        }
    }
}

