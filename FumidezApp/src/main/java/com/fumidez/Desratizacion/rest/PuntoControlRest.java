package com.fumidez.Desratizacion.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Desratizacion.db.PuntoControl;
import com.fumidez.Desratizacion.dto.PuntoControlDto;
import com.fumidez.Desratizacion.repository.PuntoControlRepository;
import com.fumidez.informe.client.OrdenRestClient;
import com.fumidez.informe.dto.OrdenDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/puntos-control")
@RequiredArgsConstructor
public class PuntoControlRest {

    private final PuntoControlRepository puntoControlRepository;
    private final OrdenRestClient ordenRestClient;
    private final ObjectMapper objectMapper;

    /*
     * ============================================================
     * OBTENER PUNTOS SEGÚN UNA ORDEN
     * ============================================================
     *
     * Regla:
     *
     * 1. Obtenemos la orden.
     * 2. Obtenemos el cliente de la orden.
     * 3. Si la orden tiene sucursal:
     *      - buscamos puntos específicos de esa sucursal.
     *      - si existen, devolvemos esos.
     * 4. Si no hay puntos de sucursal:
     *      - devolvemos los puntos generales del cliente.
     *
     * De esta forma el frontend NO necesita decidir qué puntos usar.
     */
    @GetMapping("/orden/{idOrden}")
    public ResponseEntity<List<PuntoControlDto>> findByOrden(
            @PathVariable Integer idOrden
    ) {

        OrdenDto orden = ordenRestClient.findById(idOrden);

        if (orden == null) {
            return ResponseEntity.notFound().build();
        }

        if (orden.getCliente() == null ||
                orden.getCliente().getId() == null) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }

        Integer clienteId = orden.getCliente().getId();
        Integer sucursalId = orden.getIdSucursal();

        List<PuntoControl> puntos;

        /*
         * Primero intentamos utilizar la configuración
         * específica de la sucursal.
         */
        if (sucursalId != null) {

            puntos =
                    puntoControlRepository
                            .findByClienteIdAndSucursalIdAndActivoTrueOrderByNumeroPuntoAsc(
                                    clienteId,
                                    sucursalId
                            );

            /*
             * Si la sucursal todavía no tiene configuración,
             * usamos los puntos generales del cliente.
             */
            if (puntos.isEmpty()) {

                puntos =
                        puntoControlRepository
                                .findByClienteIdAndSucursalIdIsNullAndActivoTrueOrderByNumeroPuntoAsc(
                                        clienteId
                                );
            }

        } else {

            /*
             * Orden sin sucursal:
             * utilizamos directamente los puntos generales.
             */
            puntos =
                    puntoControlRepository
                            .findByClienteIdAndSucursalIdIsNullAndActivoTrueOrderByNumeroPuntoAsc(
                                    clienteId
                            );
        }

        List<PuntoControlDto> resultado =
                puntos.stream()
                        .map(this::toDto)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    /*
     * ============================================================
     * CONSULTAR CONFIGURACIÓN DE UN CLIENTE
     * ============================================================
     */
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PuntoControlDto>> findByCliente(
            @PathVariable Integer clienteId,
            @RequestParam(required = false) Integer sucursalId
    ) {

        List<PuntoControl> puntos;

        if (sucursalId != null) {

            puntos =
                    puntoControlRepository
                            .findByClienteIdAndSucursalIdAndActivoTrueOrderByNumeroPuntoAsc(
                                    clienteId,
                                    sucursalId
                            );

            /*
             * Si la sucursal no tiene configuración propia,
             * se utilizan los puntos generales del cliente,
             * igual que en la consulta por orden.
             */
            if (puntos.isEmpty()) {

                puntos =
                        puntoControlRepository
                                .findByClienteIdAndSucursalIdIsNullAndActivoTrueOrderByNumeroPuntoAsc(
                                        clienteId
                                );
            }

        } else {

            puntos =
                    puntoControlRepository
                            .findByClienteIdAndSucursalIdIsNullAndActivoTrueOrderByNumeroPuntoAsc(
                                    clienteId
                            );
        }

        return ResponseEntity.ok(
                puntos.stream()
                        .map(this::toDto)
                        .toList()
        );
    }

    /*
     * ============================================================
     * CREAR PUNTO
     * ============================================================
     */
    @PostMapping
    public ResponseEntity<PuntoControlDto> crear(
            @RequestBody PuntoControlDto dto
    ) {

        if (dto.getClienteId() == null ||
                dto.getNumeroPunto() == null ||
                dto.getUbicacion() == null ||
                dto.getUbicacion().isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .build();
        }

        PuntoControl punto = new PuntoControl();

        punto.setClienteId(dto.getClienteId());
        punto.setSucursalId(dto.getSucursalId());
        punto.setNumeroPunto(dto.getNumeroPunto());
        punto.setUbicacion(dto.getUbicacion());
        punto.setObservaciones(dto.getObservaciones());
        punto.setTipoIdentificadorCordon(
                dto.getTipoIdentificadorCordon()
        );
        punto.setCsp(dto.getCsp());
        punto.setActivo(true);

        PuntoControl guardado =
                puntoControlRepository.save(punto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toDto(guardado));
    }

    /*
     * ============================================================
     * MODIFICAR PUNTO
     * ============================================================
     */
    @PutMapping("/{id}")
    public ResponseEntity<PuntoControlDto> actualizar(
            @PathVariable Integer id,
            @RequestBody PuntoControlDto dto
    ) {

        return puntoControlRepository
                .findById(id)
                .map(punto -> {

                    if (dto.getNumeroPunto() != null) {
                        punto.setNumeroPunto(dto.getNumeroPunto());
                    }

                    if (dto.getUbicacion() != null) {
                        punto.setUbicacion(dto.getUbicacion());
                    }

                    punto.setObservaciones(dto.getObservaciones());
                    punto.setTipoIdentificadorCordon(
                            dto.getTipoIdentificadorCordon()
                    );
                    punto.setCsp(dto.getCsp());

                    PuntoControl guardado =
                            puntoControlRepository.save(punto);

                    return ResponseEntity.ok(
                            toDto(guardado)
                    );
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    /*
     * ============================================================
     * DESACTIVAR PUNTO
     * ============================================================
     *
     * No eliminamos físicamente el registro.
     * Esto nos permitirá conservar referencias históricas.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(
            @PathVariable Integer id
    ) {

        return puntoControlRepository
                .findById(id)
                .map(punto -> {

                    punto.setActivo(false);
                    puntoControlRepository.save(punto);

                    return ResponseEntity
                            .noContent()
                            .<Void>build();
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    /*
     * ============================================================
     * CONVERSIÓN ENTITY -> DTO
     * ============================================================
     */
    private PuntoControlDto toDto(PuntoControl punto) {

        return objectMapper.convertValue(
                punto,
                PuntoControlDto.class
        );
    }
}