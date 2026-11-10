package com.fumidez.Factura.service;

import com.fumidez.Factura.client.OrdenRestClient;
import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.db.FacturaArchivo;
import com.fumidez.Factura.dto.FacturaArchivoDto;
import com.fumidez.Factura.dto.FacturaDto;
import com.fumidez.Factura.dto.OrdenDto;
import com.fumidez.Factura.repository.FacturaRepository;
import com.fumidez.Factura.repository.PagoRepository;
import com.fumidez.informe.db.InformeIpm;
import com.fumidez.informe.repository.InformeIpmRepository;
import com.fumidez.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FacturaService {

    private final OrdenRestClient ordenRestClient;
    private final FacturaRepository facturaRepository;
    private final InformeIpmRepository informeIpmRepository;
    private final PagoRepository pagoRepository;
    private final StorageService storageService;


    // =========================================================
    // CREAR FACTURA
    // =========================================================

    public Factura crearFactura(
            FacturaDto request,
            List<MultipartFile> archivos
    ) throws Exception {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Los datos de la factura son obligatorios"
            );
        }

        if (request.getIdOrden() == null) {
            throw new IllegalArgumentException(
                    "La orden de trabajo es obligatoria"
            );
        }

        OrdenDto orden =
                ordenRestClient.findById(request.getIdOrden());

        if (orden == null) {
            throw new IllegalArgumentException(
                    "La orden de trabajo no existe"
            );
        }

        InformeIpm informe =
                informeIpmRepository
                        .findByIdOrden(request.getIdOrden())
                        .orElse(null);

        BigDecimal totalFactura =
                request.getTotalFactura();

        /*
         * Si administración no envía un valor,
         * utilizamos como referencia el precio
         * registrado en el informe.
         */
        if (totalFactura == null && informe != null) {
            totalFactura = informe.getPrecio();
        }

        if (totalFactura == null
                || totalFactura.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "La factura debe tener un valor total mayor a cero"
            );
        }

        Factura factura = new Factura();

        factura.setIdOrden(request.getIdOrden());
        factura.setTotalFactura(totalFactura);

        if (orden.getCliente() != null) {
            factura.setNombreCliente(
                    orden.getCliente().getNombre()
            );
        }

        factura.setFechaEmision(
                request.getFechaEmision() != null
                        ? request.getFechaEmision()
                        : LocalDateTime.now()
        );

        factura.setFechaVencimiento(
                request.getFechaVencimiento()
        );

        /*
         * Una factura nueva todavía no representa
         * dinero recibido.
         */
        factura.setEstadoFactura("PENDIENTE");


        // =====================================================
        // ARCHIVOS
        // =====================================================

        if (archivos != null) {

            for (MultipartFile archivo : archivos) {

                if (archivo == null || archivo.isEmpty()) {
                    continue;
                }

                String key =
                        storageService.store(
                                "facturas",
                                archivo
                        );

                FacturaArchivo facturaArchivo =
                        new FacturaArchivo();

                facturaArchivo.setNombreArchivo(
                        archivo.getOriginalFilename()
                );

                facturaArchivo.setNombreArchivoServidor(
                        key.substring(
                                key.lastIndexOf('/') + 1
                        )
                );

                facturaArchivo.setRutaArchivo(null);
                facturaArchivo.setStorageKey(key);

                facturaArchivo.setTipoArchivo(
                        archivo.getContentType()
                );

                facturaArchivo.setTamanioArchivo(
                        archivo.getSize()
                );

                facturaArchivo.setFactura(factura);

                factura.getArchivos()
                        .add(facturaArchivo);
            }
        }

        return facturaRepository.save(factura);
    }


    // =========================================================
    // MAPEAR FACTURA
    // =========================================================

    public FacturaDto mapFactura(Factura factura) {

        FacturaDto dto = new FacturaDto();

        dto.setId(factura.getId());
        dto.setEstadoFactura(
                factura.getEstadoFactura()
        );
        dto.setIdOrden(factura.getIdOrden());

        dto.setTotalFactura(
                factura.getTotalFactura()
        );

        dto.setFechaEmision(
                factura.getFechaEmision()
        );

        dto.setFechaVencimiento(
                factura.getFechaVencimiento()
        );


        // =====================================================
        // DATOS DE ORDEN
        // =====================================================

        if (factura.getIdOrden() != null) {

            try {

                OrdenDto orden =
                        ordenRestClient.findById(
                                factura.getIdOrden()
                        );

                if (orden != null) {

                    dto.setFecha(orden.getFecha());

                    if (orden.getCliente() != null) {

                        dto.setNombreCliente(
                                orden.getCliente()
                                        .getNombre()
                        );

                    } else {

                        dto.setNombreCliente(
                                factura.getNombreCliente()
                        );
                    }

                    if (orden.getUsuario() != null) {

                        dto.setNombreUsuario(
                                orden.getUsuario()
                                        .getNombre()
                        );
                    }
                }

            } catch (Exception e) {

                /*
                 * Facturas históricas:
                 * si la OT ya no puede resolverse,
                 * conservamos el cliente almacenado.
                 */
                dto.setNombreCliente(
                        factura.getNombreCliente()
                );
            }

        } else {

            dto.setNombreCliente(
                    factura.getNombreCliente()
            );
        }


        // =====================================================
        // ARCHIVOS
        // =====================================================

        List<FacturaArchivoDto> archivos =
                factura.getArchivos()
                        .stream()
                        .map(archivo -> {

                            FacturaArchivoDto archivoDto =
                                    new FacturaArchivoDto();

                            archivoDto.setId(
                                    archivo.getId()
                            );

                            archivoDto.setNombreArchivo(
                                    archivo.getNombreArchivo()
                            );

                            archivoDto.setNombreArchivoServidor(
                                    archivo.getNombreArchivoServidor()
                            );

                            archivoDto.setTipoArchivo(
                                    archivo.getTipoArchivo()
                            );

                            archivoDto.setTamanioArchivo(
                                    archivo.getTamanioArchivo()
                            );

                            return archivoDto;
                        })
                        .toList();

        dto.setArchivos(archivos);

        return dto;
    }


    // =========================================================
    // LISTAR
    // =========================================================

    @Transactional(readOnly = true)
    public List<FacturaDto> findAll() {

        return facturaRepository.findAll()
                .stream()
                .map(this::mapFactura)
                .toList();
    }


    // =========================================================
    // BUSCAR POR ID
    // =========================================================

    @Transactional(readOnly = true)
    public FacturaDto findById(Integer id) {

        Factura factura =
                facturaRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Factura no encontrada"
                                )
                        );

        return mapFactura(factura);
    }


    // =========================================================
    // ACTUALIZAR
    // =========================================================

    public FacturaDto update(
            Integer id,
            FacturaDto request
    ) {

        Factura factura =
                facturaRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Factura no encontrada"
                                )
                        );

        BigDecimal totalCobrado =
                normalizar(
                        pagoRepository.obtenerTotalCobrado(id)
                );


        // =====================================================
        // ORDEN
        // =====================================================

        /*
         * Si ya existen pagos, no permitimos cambiar
         * la OT asociada a la factura.
         */
        if (request.getIdOrden() != null
                && !request.getIdOrden()
                .equals(factura.getIdOrden())) {

            if (totalCobrado.compareTo(
                    BigDecimal.ZERO
            ) > 0) {

                throw new IllegalArgumentException(
                        "No se puede cambiar la orden de una factura que ya tiene pagos registrados"
                );
            }

            OrdenDto nuevaOrden =
                    ordenRestClient.findById(
                            request.getIdOrden()
                    );

            if (nuevaOrden == null) {
                throw new IllegalArgumentException(
                        "La orden de trabajo no existe"
                );
            }

            factura.setIdOrden(
                    request.getIdOrden()
            );

            if (nuevaOrden.getCliente() != null) {
                factura.setNombreCliente(
                        nuevaOrden.getCliente()
                                .getNombre()
                );
            }
        }


        // =====================================================
        // TOTAL DE FACTURA
        // =====================================================

        if (request.getTotalFactura() != null) {

            BigDecimal nuevoTotal =
                    request.getTotalFactura();

            if (nuevoTotal.compareTo(
                    BigDecimal.ZERO
            ) <= 0) {

                throw new IllegalArgumentException(
                        "El total de la factura debe ser mayor a cero"
                );
            }

            /*
             * Nunca podemos dejar:
             *
             * Total factura < dinero ya cobrado
             */
            if (nuevoTotal.compareTo(
                    totalCobrado
            ) < 0) {

                throw new IllegalArgumentException(
                        "El total de la factura no puede ser menor al valor ya cobrado. "
                                + "Total cobrado: $"
                                + totalCobrado
                );
            }

            factura.setTotalFactura(
                    nuevoTotal
            );
        }


        // =====================================================
        // FECHAS
        // =====================================================

        if (request.getFechaEmision() != null) {

            factura.setFechaEmision(
                    request.getFechaEmision()
            );
        }

        factura.setFechaVencimiento(
                request.getFechaVencimiento()
        );


        // =====================================================
        // RECALCULAR ESTADO
        // =====================================================

        /*
         * Si modificamos el total:
         *
         * total $500 / cobrado $300 -> PARCIAL
         * total $300 / cobrado $300 -> PAGADA
         */

        recalcularEstado(
                factura,
                totalCobrado
        );

        Factura guardada =
                facturaRepository.save(factura);

        return mapFactura(guardada);
    }


    // =========================================================
    // CAMBIAR ESTADO
    // =========================================================

    public FacturaDto cambiarEstado(
            Integer id,
            String estado
    ) {

        Factura factura =
                facturaRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Factura no encontrada"
                                )
                        );

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "El estado es obligatorio"
            );
        }

        String nuevoEstado =
                estado.trim().toUpperCase();


        // =====================================================
        // ESTADOS AUTOMÁTICOS
        // =====================================================

        if ("PAGADA".equals(nuevoEstado)
                || "PARCIAL".equals(nuevoEstado)) {

            throw new IllegalArgumentException(
                    "El estado "
                            + nuevoEstado
                            + " se calcula automáticamente según los pagos registrados"
            );
        }


        if (!"PENDIENTE".equals(nuevoEstado)
                && !"ANULADA".equals(nuevoEstado)) {

            throw new IllegalArgumentException(
                    "Estado de factura no válido"
            );
        }


        BigDecimal totalCobrado =
                normalizar(
                        pagoRepository.obtenerTotalCobrado(id)
                );


        // =====================================================
        // ANULAR
        // =====================================================

        if ("ANULADA".equals(nuevoEstado)) {

            if (totalCobrado.compareTo(
                    BigDecimal.ZERO
            ) > 0) {

                throw new IllegalArgumentException(
                        "No se puede anular una factura que tiene pagos registrados"
                );
            }

            factura.setEstadoFactura(
                    "ANULADA"
            );

            facturaRepository.save(factura);

            return mapFactura(factura);
        }


        // =====================================================
        // VOLVER A PENDIENTE
        // =====================================================

        /*
         * Una factura anulada puede volver a PENDIENTE
         * solamente si no tiene pagos.
         */

        if (totalCobrado.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            throw new IllegalArgumentException(
                    "El estado de una factura con pagos se calcula automáticamente"
            );
        }

        factura.setEstadoFactura(
                "PENDIENTE"
        );

        facturaRepository.save(factura);

        return mapFactura(factura);
    }


    // =========================================================
    // ELIMINAR
    // =========================================================

    public void delete(Integer id) {

        Factura factura =
                facturaRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Factura no encontrada"
                                )
                        );


        // =====================================================
        // PROTECCIÓN FINANCIERA
        // =====================================================

        if (pagoRepository.existsByFacturaId(id)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar una factura que tiene pagos registrados"
            );
        }


        // =====================================================
        // ELIMINAR ARCHIVOS
        // =====================================================

        factura.getArchivos()
                .forEach(archivo -> {

                    if (archivo.getStorageKey() != null
                            && !archivo
                            .getStorageKey()
                            .isBlank()) {

                        storageService.delete(
                                archivo.getStorageKey()
                        );
                    }
                });

        facturaRepository.delete(factura);
    }


    // =========================================================
    // RECALCULAR ESTADO FINANCIERO
    // =========================================================

    private void recalcularEstado(
            Factura factura,
            BigDecimal totalCobrado
    ) {

        /*
         * Una factura anulada continúa anulada
         * mientras no sea reactivada explícitamente.
         */
        if ("ANULADA".equalsIgnoreCase(
                factura.getEstadoFactura()
        )) {
            return;
        }

        BigDecimal totalFactura =
                normalizar(
                        factura.getTotalFactura()
                );

        if (totalCobrado.compareTo(
                BigDecimal.ZERO
        ) <= 0) {

            factura.setEstadoFactura(
                    "PENDIENTE"
            );

            return;
        }

        if (totalCobrado.compareTo(
                totalFactura
        ) < 0) {

            factura.setEstadoFactura(
                    "PARCIAL"
            );

            return;
        }

        factura.setEstadoFactura(
                "PAGADA"
        );
    }


    // =========================================================
    // UTILIDADES
    // =========================================================

    private BigDecimal normalizar(
            BigDecimal valor
    ) {

        return valor == null
                ? BigDecimal.ZERO
                : valor;
    }
}