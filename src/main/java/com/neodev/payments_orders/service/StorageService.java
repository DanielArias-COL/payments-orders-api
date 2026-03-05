package com.neodev.payments_orders.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * Hola Mundo: Interfaz para servicio de almacenamiento de archivos.
 *
 * Responsabilidad: Definir contrato para operaciones de storage.
 * Relación: Implementada por LocalStorageService (dev) o S3StorageService (prod).
 * Por qué existe: Desacopla la lógica de almacenamiento, facilita cambiar de proveedor.
 */
public interface StorageService {

    /**
     * Sube un archivo al storage.
     *
     * @param file    Archivo a subir
     * @param orderId ID de la orden asociada
     * @return URL o ruta del archivo almacenado
     */
    String uploadFile(MultipartFile file, Long orderId);

    /**
     * Descarga un archivo del storage.
     *
     * @param orderId ID de la orden
     * @return ResponseEntity con el archivo
     */
    ResponseEntity<byte[]> downloadFile(Long orderId);

    /**
     * Elimina un archivo del storage.
     *
     * @param orderId ID de la orden
     */
    void deleteFile(Long orderId);
}

