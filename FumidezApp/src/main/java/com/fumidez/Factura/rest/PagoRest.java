package com.fumidez.Factura.rest;

import com.fumidez.Factura.db.Pago;
import com.fumidez.Factura.dto.PagoRequest;
import com.fumidez.Factura.service.PagoService;
import com.fumidez.storage.StorageService;
import com.fumidez.storage.StoredObject;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/pago")
@RequiredArgsConstructor
public class PagoRest {

    private final PagoService pagoService;
    private final StorageService storageService;


    // =========================================================
    // REGISTRAR COBRO
    // =========================================================

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarPago(
            @RequestPart("pago") PagoRequest request,
            @RequestPart(
                    value = "comprobante",
                    required = false
            ) MultipartFile comprobante,
            Authentication authentication
    ) {

        try {

            /*
             * El usuario está autenticado mediante JWT.
             *
             * En el siguiente paso resolveremos authentication.getName()
             * contra UsuarioRepository para obtener el ID real.
             *
             * No aceptamos idUsuario desde el frontend.
             */
            Integer idUsuario = null;

            return ResponseEntity.ok(
                    pagoService.registrarPago(
                            request,
                            comprobante,
                            idUsuario
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "No fue posible registrar el pago: "
                                    + e.getMessage()
                    );
        }
    }


    // =========================================================
    // PAGOS DE UNA FACTURA
    // =========================================================

    @GetMapping("/factura/{idFactura}")
    public ResponseEntity<?> obtenerPagosFactura(
            @PathVariable Integer idFactura
    ) {

        try {

            return ResponseEntity.ok(
                    pagoService.obtenerPagosFactura(idFactura)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // RESUMEN FINANCIERO DE UNA FACTURA
    // =========================================================

    @GetMapping("/factura/{idFactura}/resumen")
    public ResponseEntity<?> obtenerResumenFactura(
            @PathVariable Integer idFactura
    ) {

        try {

            return ResponseEntity.ok(
                    pagoService.obtenerResumenFactura(idFactura)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // COMPROBANTE DEL PAGO
    // =========================================================

    @GetMapping("/{id}/comprobante")
    public ResponseEntity<?> obtenerComprobante(
            @PathVariable Integer id
    ) {

        try {

            Pago pago = pagoService.obtenerEntidad(id);

            if (
                    pago.getComprobanteStorageKey() == null
                            || pago.getComprobanteStorageKey()
                            .isBlank()
            ) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            String mime =
                    pago.getComprobanteMimeType() == null
                            || pago.getComprobanteMimeType()
                            .isBlank()
                            ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                            : pago.getComprobanteMimeType();

            StoredObject stored =
                    storageService.load(
                            pago.getComprobanteStorageKey(),
                            mime,
                            pago.getComprobanteNombre()
                    );

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(mime)
                    )
                    .contentLength(stored.size())
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(
                                    pago.getComprobanteNombre()
                            )
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    stored.inputStream()
                            )
                    );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "No fue posible obtener el comprobante: "
                                    + e.getMessage()
                    );
        }
    }


    // =========================================================
    // UTILIDADES
    // =========================================================

    private String safeName(String name) {

        if (name == null || name.isBlank()) {
            return "comprobante";
        }

        return name.replace("\"", "");
    }
}