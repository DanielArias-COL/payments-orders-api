package com.neodev.payments_orders.service;

import com.neodev.payments_orders.exception.ResourceNotFoundException;
import com.neodev.payments_orders.exception.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Hola Mundo: Implementación de StorageService usando sistema de archivos local.
 *
 * Responsabilidad: Almacenar y recuperar archivos en disco local.
 * Relación: Implementa StorageService, usado por InvoiceController.
 * Por qué existe: Solución simple para desarrollo. En producción se cambiaría por S3.
 */
@Service
public class LocalStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);

    @Value("${storage.local.path:./uploads}")
    private String storagePath;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        rootLocation = Paths.get(storagePath);
        try {
            Files.createDirectories(rootLocation);
            log.info("Directorio de almacenamiento inicializado: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new StorageException("No se pudo crear el directorio de almacenamiento", e);
        }
    }

    @Override
    public String uploadFile(MultipartFile file, Long orderId) {
        try {
            if (file.isEmpty()) {
                throw new StorageException("No se puede almacenar un archivo vacío");
            }

            String originalFilename = Optional.ofNullable(file.getOriginalFilename())
                    .orElse("invoice");
            String extension = getFileExtension(originalFilename);
            String filename = "order_" + orderId + "_invoice" + extension;

            Path destinationFile = rootLocation.resolve(filename).normalize().toAbsolutePath();

            // Validar que el archivo destino esté dentro del directorio permitido
            if (!destinationFile.getParent().equals(rootLocation.toAbsolutePath())) {
                throw new StorageException("No se permite almacenar archivos fuera del directorio configurado");
            }

            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

            log.info("Archivo almacenado: {}", destinationFile);
            return destinationFile.toString();

        } catch (IOException e) {
            throw new StorageException("Error al almacenar el archivo: " + e.getMessage(), e);
        }
    }

    @Override
    public ResponseEntity<byte[]> downloadFile(Long orderId) {
        try {
            Path file = findFileByOrderId(orderId);

            if (file == null) {
                throw new ResourceNotFoundException("Factura no encontrada para la orden " + orderId);
            }

            byte[] content = Files.readAllBytes(file);
            String contentType = Files.probeContentType(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                    .body(content);

        } catch (IOException e) {
            throw new StorageException("Error al leer el archivo: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFile(Long orderId) {
        try {
            Path file = findFileByOrderId(orderId);
            if (file != null) {
                Files.deleteIfExists(file);
                log.info("Archivo eliminado para orden: {}", orderId);
            }
        } catch (IOException e) {
            throw new StorageException("Error al eliminar el archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Busca el archivo de factura por ID de orden.
     */
    private Path findFileByOrderId(Long orderId) throws IOException {
        String prefix = "order_" + orderId + "_invoice";

        try (Stream<Path> files = Files.list(rootLocation)) {
            return files
                    .filter(path -> path.getFileName().toString().startsWith(prefix))
                    .findFirst()
                    .orElse(null);
        }
    }

    /**
     * Obtiene la extensión de un archivo.
     */
    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex > 0) ? filename.substring(dotIndex) : "";
    }
}

