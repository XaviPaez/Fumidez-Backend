package com.fumidez.Factura.service;

import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.db.Pago;
import com.fumidez.Factura.dto.FacturaFinancieraDto;
import com.fumidez.Factura.dto.PagoDto;
import com.fumidez.Factura.dto.PagoRequest;
import com.fumidez.Factura.repository.FacturaRepository;
import com.fumidez.Factura.repository.PagoRepository;
import com.fumidez.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PagoService {

    private final PagoRepository pagoRepository;
    private final FacturaRepository facturaRepository;
    private final StorageService storageService;


    // =========================================================
    // REGISTRAR PAGO
    // =========================================================

    public PagoDto registrarPago(
            PagoRequest request,
            MultipartFile comprobante,
            Integer idUsuario
    ) throws Exception {

        validarRequest(request);

        Factura factura = facturaRepository.findById(request.getIdFactura())
                .orElseThrow(() ->
                        new IllegalArgumentException("Factura no encontrada")
                );

        validarFacturaParaPago(factura);

        BigDecimal totalFactura = normalizar(factura.getTotalFactura());

        BigDecimal totalCobradoActual =
                normalizar(
                        pagoRepository.obtenerTotalCobrado(
                                factura.getId()
                        )
                );

        BigDecimal saldoPendiente =
                totalFactura.subtract(totalCobradoActual);

        /*
         * Segunda protección.
         *
         * Una factura que ya no tiene saldo pendiente
         * no debe aceptar más pagos.
         */
        if (saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "La factura ya se encuentra pagada"
            );
        }

        /*
         * Evitamos sobrepagos.
         *
         * Ejemplo:
         *
         * Total factura: $500
         * Ya cobrado:    $400
         * Pendiente:     $100
         *
         * Nuevo pago $150 -> ERROR
         */
        if (request.getMonto().compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException(
                    "El pago supera el saldo pendiente de la factura. "
                            + "Saldo pendiente: $"
                            + saldoPendiente
            );
        }

        Pago pago = new Pago();

        pago.setFactura(factura);

        pago.setFechaPago(
                request.getFechaPago() != null
                        ? request.getFechaPago()
                        : LocalDateTime.now()
        );

        pago.setMonto(request.getMonto());
        pago.setFormaPago(request.getFormaPago());
        pago.setNumeroComprobante(
                limpiar(request.getNumeroComprobante())
        );
        pago.setObservacion(
                limpiar(request.getObservacion())
        );

        /*
         * Este valor debe venir del usuario autenticado,
         * no directamente del formulario.
         */
        pago.setIdUsuario(idUsuario);


        // =====================================================
        // COMPROBANTE
        // =====================================================

        if (comprobante != null && !comprobante.isEmpty()) {

            String key = storageService.store(
                    "pagos",
                    comprobante
            );

            pago.setComprobanteStorageKey(key);
            pago.setComprobanteNombre(
                    comprobante.getOriginalFilename()
            );
            pago.setComprobanteMimeType(
                    comprobante.getContentType()
            );
        }


        Pago pagoGuardado = pagoRepository.save(pago);


        // =====================================================
        // ACTUALIZAR ESTADO DE LA FACTURA
        // =====================================================

        BigDecimal nuevoTotalCobrado =
                totalCobradoActual.add(
                        pagoGuardado.getMonto()
                );

        actualizarEstadoFactura(
                factura,
                totalFactura,
                nuevoTotalCobrado
        );

        return mapPago(pagoGuardado);
    }


    // =========================================================
    // LISTAR PAGOS DE UNA FACTURA
    // =========================================================

    @Transactional(readOnly = true)
    public List<PagoDto> obtenerPagosFactura(
            Integer idFactura
    ) {

        if (!facturaRepository.existsById(idFactura)) {
            throw new IllegalArgumentException(
                    "Factura no encontrada"
            );
        }

        return pagoRepository
                .findByFacturaIdOrderByFechaPagoDesc(idFactura)
                .stream()
                .map(this::mapPago)
                .toList();
    }


    // =========================================================
    // INFORMACIÓN FINANCIERA DE UNA FACTURA
    // =========================================================

    @Transactional(readOnly = true)
    public FacturaFinancieraDto obtenerResumenFactura(
            Integer idFactura
    ) {

        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Factura no encontrada"
                        )
                );

        BigDecimal totalFactura =
                normalizar(factura.getTotalFactura());

        BigDecimal totalCobrado =
                normalizar(
                        pagoRepository.obtenerTotalCobrado(
                                factura.getId()
                        )
                );

        BigDecimal saldoPendiente =
                totalFactura.subtract(totalCobrado);

        /*
         * Por seguridad, nunca presentamos saldo negativo.
         */
        if (saldoPendiente.compareTo(BigDecimal.ZERO) < 0) {
            saldoPendiente = BigDecimal.ZERO;
        }

        FacturaFinancieraDto dto =
                new FacturaFinancieraDto();

        dto.setIdFactura(factura.getId());
        dto.setIdOrden(factura.getIdOrden());
        dto.setNombreCliente(factura.getNombreCliente());

        dto.setFechaEmision(
                factura.getFechaEmision()
        );

        dto.setFechaVencimiento(
                factura.getFechaVencimiento()
        );

        dto.setEstadoFactura(
                factura.getEstadoFactura()
        );

        dto.setTotalFactura(totalFactura);
        dto.setTotalCobrado(totalCobrado);
        dto.setSaldoPendiente(saldoPendiente);


        // =====================================================
        // VENCIMIENTO
        // =====================================================

        calcularVencimiento(
                factura,
                saldoPendiente,
                dto
        );


        // =====================================================
        // PAGOS
        // =====================================================

        List<PagoDto> pagos =
                pagoRepository
                        .findByFacturaIdOrderByFechaPagoDesc(
                                factura.getId()
                        )
                        .stream()
                        .map(this::mapPago)
                        .toList();

        dto.setPagos(pagos);

        return dto;
    }


    // =========================================================
    // OBTENER UN PAGO
    // =========================================================

    @Transactional(readOnly = true)
    public Pago obtenerEntidad(Integer id) {

        return pagoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pago no encontrado"
                        )
                );
    }


    // =========================================================
    // VALIDACIONES
    // =========================================================

    private void validarRequest(PagoRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Los datos del pago son obligatorios"
            );
        }

        if (request.getIdFactura() == null) {
            throw new IllegalArgumentException(
                    "La factura es obligatoria"
            );
        }

        if (request.getMonto() == null) {
            throw new IllegalArgumentException(
                    "El monto del pago es obligatorio"
            );
        }

        if (request.getMonto()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El monto del pago debe ser mayor a cero"
            );
        }

        if (request.getFormaPago() == null) {
            throw new IllegalArgumentException(
                    "La forma de pago es obligatoria"
            );
        }
    }


    private void validarFacturaParaPago(
            Factura factura
    ) {

        if (factura.getTotalFactura() == null) {
            throw new IllegalArgumentException(
                    "La factura no tiene un valor total registrado"
            );
        }

        if (factura.getTotalFactura()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El total de la factura debe ser mayor a cero"
            );
        }

        if ("ANULADA".equalsIgnoreCase(
                factura.getEstadoFactura()
        )) {

            throw new IllegalArgumentException(
                    "No se pueden registrar pagos en una factura anulada"
            );
        }
    }


    // =========================================================
    // ESTADO DE FACTURA
    // =========================================================

    private void actualizarEstadoFactura(
            Factura factura,
            BigDecimal totalFactura,
            BigDecimal totalCobrado
    ) {

        if ("ANULADA".equalsIgnoreCase(
                factura.getEstadoFactura()
        )) {
            return;
        }

        if (totalCobrado.compareTo(BigDecimal.ZERO) <= 0) {

            factura.setEstadoFactura("PENDIENTE");

        } else if (
                totalCobrado.compareTo(totalFactura) < 0
        ) {

            factura.setEstadoFactura("PARCIAL");

        } else {

            factura.setEstadoFactura("PAGADA");
        }

        facturaRepository.save(factura);
    }


    // =========================================================
    // VENCIMIENTO
    // =========================================================

    private void calcularVencimiento(
            Factura factura,
            BigDecimal saldoPendiente,
            FacturaFinancieraDto dto
    ) {

        LocalDate vencimiento =
                factura.getFechaVencimiento();

        /*
         * Si ya está completamente pagada,
         * no la consideramos vencida.
         */
        if (saldoPendiente.compareTo(
                BigDecimal.ZERO
        ) <= 0) {

            dto.setVencida(false);
            dto.setDiasVencida(0L);
            return;
        }

        if (vencimiento == null) {
            dto.setVencida(false);
            dto.setDiasVencida(0L);
            return;
        }

        LocalDate hoy = LocalDate.now();

        if (hoy.isAfter(vencimiento)) {

            dto.setVencida(true);

            dto.setDiasVencida(
                    ChronoUnit.DAYS.between(
                            vencimiento,
                            hoy
                    )
            );

        } else {

            dto.setVencida(false);
            dto.setDiasVencida(0L);
        }
    }


    // =========================================================
    // MAPEO
    // =========================================================

    private PagoDto mapPago(Pago pago) {

        PagoDto dto = new PagoDto();

        dto.setId(pago.getId());

        if (pago.getFactura() != null) {
            dto.setIdFactura(
                    pago.getFactura().getId()
            );
        }

        dto.setFechaPago(
                pago.getFechaPago()
        );

        dto.setMonto(
                pago.getMonto()
        );

        dto.setFormaPago(
                pago.getFormaPago()
        );

        dto.setNumeroComprobante(
                pago.getNumeroComprobante()
        );

        dto.setObservacion(
                pago.getObservacion()
        );

        dto.setIdUsuario(
                pago.getIdUsuario()
        );

        dto.setTieneComprobante(
                pago.getComprobanteStorageKey() != null
                        && !pago.getComprobanteStorageKey()
                        .isBlank()
        );

        dto.setComprobanteNombre(
                pago.getComprobanteNombre()
        );

        dto.setComprobanteMimeType(
                pago.getComprobanteMimeType()
        );

        return dto;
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


    private String limpiar(String valor) {

        if (valor == null) {
            return null;
        }

        String limpio = valor.trim();

        return limpio.isEmpty()
                ? null
                : limpio;
    }
}