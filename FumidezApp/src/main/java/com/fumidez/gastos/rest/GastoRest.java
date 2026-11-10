package com.fumidez.gastos.rest;

import com.fumidez.gastos.db.Gasto;
import com.fumidez.gastos.dto.GastoRequest;
import com.fumidez.gastos.enums.CategoriaGasto;
import com.fumidez.gastos.repository.GastoRepository;
import com.fumidez.gastos.service.GastoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import com.fumidez.gastos.dto.GastoResumenDto;
import com.fumidez.gastos.dto.GastoFormRequest;
import com.fumidez.storage.StoredObject;
import com.fumidez.storage.StorageService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
@RestController
@RequestMapping("/gastos")
@RequiredArgsConstructor
public class GastoRest {

    private final GastoService gastoService;
    private final GastoRepository gastoRepository;
    private final StorageService storageService;

    // =====================================================
    // REGISTRAR GASTO MANUAL
    // =====================================================

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> registrarGasto(
            @ModelAttribute GastoFormRequest request,
            Authentication authentication
    ) {

        if (
                authentication == null
                        ||
                        authentication.getName() == null
        ) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario no autenticado");
        }


        try {

            Gasto gasto =
                    gastoService
                            .registrarGastoConComprobante(
                                    request,
                                    authentication.getName()
                            );


            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(gasto);


        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
    @GetMapping("/{id}/comprobante")
    public ResponseEntity<?> obtenerComprobante(
            @PathVariable Integer id
    ) {

        Gasto gasto =
                gastoRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Gasto no encontrado"
                                )
                        );


        if (
                gasto.getComprobanteStorageKey() == null
                        ||
                        gasto.getComprobanteStorageKey().isBlank()
        ) {

            return ResponseEntity
                    .notFound()
                    .build();
        }


        String mime =
                gasto.getComprobanteMimeType() != null
                        ? gasto.getComprobanteMimeType()
                        : MediaType.APPLICATION_OCTET_STREAM_VALUE;


        StoredObject stored =
                storageService.load(
                        gasto.getComprobanteStorageKey(),
                        mime,
                        gasto.getComprobanteNombre()
                );


        return ResponseEntity
                .ok()
                .contentType(
                        MediaType.parseMediaType(mime)
                )
                .contentLength(
                        stored.size()
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\""
                                +
                                safeName(
                                        gasto.getComprobanteNombre()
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
    // LISTAR TODOS LOS GASTOS MANUALES
    // =====================================================

    @GetMapping
    public List<Gasto> listar() {

        return gastoRepository
                .findAll()
                .stream()
                .sorted(
                        (a, b) ->
                                b.getFecha()
                                        .compareTo(a.getFecha())
                )
                .toList();
    }


    // =====================================================
    // CONSULTAR GASTOS POR MES
    // =====================================================

    @GetMapping("/mes")
    public List<Gasto> listarPorMes(
            @RequestParam Integer anio,
            @RequestParam Integer mes
    ) {

        LocalDate primerDia =
                LocalDate.of(anio, mes, 1);

        LocalDate ultimoDia =
                primerDia.withDayOfMonth(
                        primerDia.lengthOfMonth()
                );

        LocalDateTime desde =
                primerDia.atStartOfDay();

        LocalDateTime hasta =
                ultimoDia.atTime(LocalTime.MAX);

        return gastoRepository
                .findByFechaBetweenOrderByFechaDesc(
                        desde,
                        hasta
                );
    }


    // =====================================================
    // CONSULTAR GASTOS DE UNA ORDEN
    // =====================================================

    @GetMapping("/orden/{idOrden}")
    public List<Gasto> listarPorOrden(
            @PathVariable Integer idOrden
    ) {

        return gastoRepository
                .findByIdOrdenOrderByFechaDesc(
                        idOrden
                );
    }


    // =====================================================
    // CONSULTAR POR CATEGORÍA Y MES
    // =====================================================

    @GetMapping("/categoria/{categoria}/mes")
    public List<Gasto> listarPorCategoriaMes(
            @PathVariable CategoriaGasto categoria,
            @RequestParam Integer anio,
            @RequestParam Integer mes
    ) {

        LocalDate primerDia =
                LocalDate.of(anio, mes, 1);

        LocalDate ultimoDia =
                primerDia.withDayOfMonth(
                        primerDia.lengthOfMonth()
                );

        return gastoRepository
                .findByCategoriaAndFechaBetweenOrderByFechaDesc(
                        categoria,
                        primerDia.atStartOfDay(),
                        ultimoDia.atTime(LocalTime.MAX)
                );
    }
    @GetMapping("/resumen")
    public ResponseEntity<?> obtenerResumen(
            @RequestParam Integer anio,
            @RequestParam Integer mes
    ) {

        try {

            GastoResumenDto resumen =
                    gastoService.obtenerResumenMensual(
                            anio,
                            mes
                    );

            return ResponseEntity.ok(
                    resumen
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }
    private String safeName(String name) {
        return name == null
                ? "comprobante"
                : name.replace("\"", "");
    }
    @PutMapping(
            path = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> actualizarGasto(
            @PathVariable Integer id,
            @ModelAttribute GastoFormRequest request,
            Authentication authentication
    ) {

        if (
                authentication == null
                        ||
                        authentication.getName() == null
        ) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario no autenticado");
        }


        try {

            Gasto gasto =
                    gastoService.actualizarGasto(
                            id,
                            request,
                            authentication.getName()
                    );


            return ResponseEntity.ok(
                    gasto
            );


        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerGasto(
            @PathVariable Integer id
    ) {

        return gastoRepository
                .findById(id)
                .<ResponseEntity<?>>map(
                        ResponseEntity::ok
                )
                .orElseGet(() ->
                        ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body("Gasto no encontrado")
                );
    }
}