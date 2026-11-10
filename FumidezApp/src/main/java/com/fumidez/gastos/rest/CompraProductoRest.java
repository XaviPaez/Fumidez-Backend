package com.fumidez.gastos.rest;

import com.fumidez.gastos.db.CompraProducto;
import com.fumidez.gastos.dto.CompraProductoRequest;
import com.fumidez.gastos.repository.CompraProductoRepository;
import com.fumidez.gastos.service.CompraProductoService;
import com.fumidez.storage.StoredObject;
import com.fumidez.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


@RestController
@RequestMapping("/gastos/compras-productos")
@RequiredArgsConstructor
public class CompraProductoRest {

    private final CompraProductoService compraProductoService;

    private final CompraProductoRepository compraProductoRepository;

    private final StorageService storageService;


    // =====================================================
    // REGISTRAR COMPRA
    // =====================================================

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> registrarCompra(
            @ModelAttribute CompraProductoRequest request,
            Authentication authentication
    ) {

        if (
                authentication == null
                        ||
                        authentication.getName() == null
        ) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            "Usuario no autenticado"
                    );
        }


        try {

            CompraProducto compra =
                    compraProductoService
                            .registrarCompra(
                                    request,
                                    authentication.getName()
                            );


            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(
                            compra
                    );


        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }


    // =====================================================
    // LISTAR TODAS LAS COMPRAS
    // =====================================================

    @GetMapping
    public List<CompraProducto> listar() {

        return compraProductoRepository
                .findAll()
                .stream()
                .sorted(
                        (a, b) ->
                                b.getFecha()
                                        .compareTo(
                                                a.getFecha()
                                        )
                )
                .toList();
    }


    // =====================================================
    // CONSULTAR COMPRA POR ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(
            @PathVariable Integer id
    ) {

        return compraProductoRepository
                .findById(id)
                .<ResponseEntity<?>>map(
                        ResponseEntity::ok
                )
                .orElseGet(() ->
                        ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(
                                        "Compra no encontrada"
                                )
                );
    }


    // =====================================================
    // CONSULTAR POR PRODUCTO
    // =====================================================

    @GetMapping("/producto/{idProducto}")
    public List<CompraProducto> listarPorProducto(
            @PathVariable Integer idProducto
    ) {

        return compraProductoRepository
                .findByIdProductoOrderByFechaDesc(
                        idProducto
                );
    }


    // =====================================================
    // CONSULTAR POR MES
    // =====================================================

    @GetMapping("/mes")
    public List<CompraProducto> listarPorMes(
            @RequestParam Integer anio,
            @RequestParam Integer mes
    ) {

        LocalDate primerDia =
                LocalDate.of(
                        anio,
                        mes,
                        1
                );


        LocalDate ultimoDia =
                primerDia.withDayOfMonth(
                        primerDia.lengthOfMonth()
                );


        LocalDateTime desde =
                primerDia.atStartOfDay();


        LocalDateTime hasta =
                ultimoDia.atTime(
                        LocalTime.MAX
                );


        return compraProductoRepository
                .findByFechaBetweenOrderByFechaDesc(
                        desde,
                        hasta
                );
    }


    // =====================================================
    // OBTENER COMPROBANTE
    // =====================================================

    @GetMapping("/{id}/comprobante")
    public ResponseEntity<?> obtenerComprobante(
            @PathVariable Integer id
    ) {

        CompraProducto compra =
                compraProductoRepository
                        .findById(id)
                        .orElse(null);


        if (compra == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "Compra no encontrada"
                    );
        }


        if (
                compra.getComprobanteStorageKey() == null
                        ||
                        compra.getComprobanteStorageKey()
                                .isBlank()
        ) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La compra no tiene comprobante"
                    );
        }


        String mime =
                compra.getComprobanteMimeType() != null
                        &&
                        !compra.getComprobanteMimeType()
                                .isBlank()
                        ? compra.getComprobanteMimeType()
                        : MediaType.APPLICATION_OCTET_STREAM_VALUE;


        StoredObject stored =
                storageService.load(
                        compra.getComprobanteStorageKey(),
                        mime,
                        compra.getComprobanteNombre()
                );


        return ResponseEntity
                .ok()
                .contentType(
                        MediaType.parseMediaType(
                                mime
                        )
                )
                .contentLength(
                        stored.size()
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\""
                                +
                                safeName(
                                        compra.getComprobanteNombre()
                                )
                                +
                                "\""
                )
                .body(
                        new InputStreamResource(
                                stored.inputStream()
                        )
                );
    }

// =====================================================
// ACTUALIZAR COMPRA
// =====================================================

    @PutMapping(
            path = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> actualizarCompra(
            @PathVariable Integer id,
            @ModelAttribute CompraProductoRequest request,
            Authentication authentication
    ) {

        if (
                authentication == null
                        ||
                        authentication.getName() == null
        ) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            "Usuario no autenticado"
                    );
        }


        try {

            CompraProducto compra =
                    compraProductoService
                            .actualizarCompra(
                                    id,
                                    request,
                                    authentication.getName()
                            );


            return ResponseEntity
                    .ok(
                            compra
                    );


        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }   
    // =====================================================
    // NOMBRE SEGURO
    // =====================================================

    private String safeName(
            String name
    ) {

        return name == null
                ? "comprobante"
                : name.replace(
                "\"",
                ""
        );
    }
}