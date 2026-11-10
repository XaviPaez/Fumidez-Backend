package com.fumidez.finanzas.rest;

import com.fumidez.finanzas.dto.FinanzasResumenDto;
import com.fumidez.finanzas.service.FinanzasService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/finanzas")
@RequiredArgsConstructor
public class FinanzasRest {

    private final FinanzasService finanzasService;

    // =====================================================
    // RESUMEN FINANCIERO MENSUAL
    // =====================================================

    @GetMapping("/resumen")
    public ResponseEntity<?> obtenerResumen(
            @RequestParam Integer anio,
            @RequestParam Integer mes
    ) {

        try {

            FinanzasResumenDto resumen =
                    finanzasService.obtenerResumenMensual(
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
}