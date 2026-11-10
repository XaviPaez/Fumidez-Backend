package com.fumidez.Factura.rest;

import com.fumidez.Factura.client.OrdenRestClient;
import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.dto.FacturaDto;
import com.fumidez.Factura.repository.FacturaRepository;
import com.fumidez.Factura.repository.FacturaArchivoRepository;
import com.fumidez.Factura.db.FacturaArchivo;
import com.fumidez.storage.StorageService;
import com.fumidez.storage.StoredObject;
import com.fumidez.Factura.service.FacturaService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.core.io.InputStreamResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/factura")
@Transactional
@ApplicationScope
public class FacturaRest {

    @Autowired
    private FacturaRepository facturaRepository;
    @Autowired
    private OrdenRestClient ordenRestClient;
    @Autowired
    private FacturaService facturaService;
    @Autowired
    private FacturaArchivoRepository facturaArchivoRepository;
    @Autowired
    private StorageService storageService;
    @Value("${app.storage.legacy-invoice-root:../Factura/uploads/facturas}")
    private String legacyInvoiceRoot;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
            @RequestPart("factura") FacturaDto factura,
            @RequestPart(value = "archivos", required = false)
            List<MultipartFile> archivos) {

        System.out.println("========================");
        System.out.println("ENTRO AL ENDPOINT CREATE");
        System.out.println("========================");
        try {

            facturaService.crearFactura(factura, archivos);

            return ResponseEntity.ok("Factura creada correctamente");

        } catch (Exception e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }

    }
    @GetMapping
    public ResponseEntity<?> findAll() {

        return ResponseEntity.ok(
                facturaService.findAll()
        );

    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Integer id) {

        return ResponseEntity.ok(
                facturaService.findById(id)
        );

    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody FacturaDto facturaDto) {

        try {

            return ResponseEntity.ok(
                    facturaService.update(id, facturaDto)
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Integer id) {

        try {

            facturaService.delete(id);

            return ResponseEntity.ok("Factura eliminada correctamente");

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }

    }
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        try {

            return ResponseEntity.ok(
                    facturaService.cambiarEstado(id, estado)
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }

    }
    @GetMapping("/archivo/{id}")
    public ResponseEntity<?> obtenerArchivo(@PathVariable Integer id) {
        try {
            FacturaArchivo archivo = facturaArchivoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Archivo de factura no encontrado"));
            String mime = archivo.getTipoArchivo() == null
                    ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                    : archivo.getTipoArchivo();

            if (archivo.getStorageKey() != null && !archivo.getStorageKey().isBlank()) {
                StoredObject stored = storageService.load(archivo.getStorageKey(), mime, archivo.getNombreArchivo());
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(mime))
                        .contentLength(stored.size())
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + safeName(archivo.getNombreArchivo()) + "\"")
                        .body(new InputStreamResource(stored.inputStream()));
            }

            // Compatibilidad temporal con facturas históricas almacenadas en uploads/facturas.
            Path root = Path.of(legacyInvoiceRoot).toAbsolutePath().normalize();
            Path legacy = root.resolve(archivo.getNombreArchivoServidor()).normalize();
            if (!legacy.startsWith(root) || !Files.exists(legacy)) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mime))
                    .contentLength(Files.size(legacy))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + safeName(archivo.getNombreArchivo()) + "\"")
                    .body(new InputStreamResource(Files.newInputStream(legacy)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private String safeName(String name) {
        return name == null ? "archivo" : name.replace("\"", "");
    }

}