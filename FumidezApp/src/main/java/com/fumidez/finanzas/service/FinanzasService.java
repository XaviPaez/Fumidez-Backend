package com.fumidez.finanzas.service;

import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.repository.FacturaRepository;
import com.fumidez.Factura.repository.PagoRepository;
import com.fumidez.finanzas.dto.FinanzasResumenDto;
import com.fumidez.gastos.dto.GastoResumenDto;
import com.fumidez.gastos.service.GastoService;
import com.fumidez.informe.repository.InformeIpmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanzasService {

    private final InformeIpmRepository informeIpmRepository;
    private final FacturaRepository facturaRepository;
    private final PagoRepository pagoRepository;
    private final GastoService gastoService;

    // =====================================================
    // RESUMEN FINANCIERO MENSUAL
    // =====================================================

    @Transactional(readOnly = true)
    public FinanzasResumenDto obtenerResumenMensual(
            Integer anio,
            Integer mes
    ) {

        validarPeriodo(anio, mes);

        // =================================================
        // RANGO DEL MES
        //
        // Usamos:
        // desde = primer día del mes 00:00
        // hasta = primer día del siguiente mes 00:00
        //
        // El límite superior es exclusivo.
        // =================================================

        LocalDate primerDia =
                LocalDate.of(
                        anio,
                        mes,
                        1
                );

        LocalDate primerDiaSiguienteMes =
                primerDia.plusMonths(1);

        LocalDateTime desde =
                primerDia.atStartOfDay();

        LocalDateTime hasta =
                primerDiaSiguienteMes.atStartOfDay();


        // =================================================
        // EJECUTADO
        //
        // InformeIpm.precio
        // según la fecha de la OrdenTrabajo.
        //
        // OrdenTrabajo.fecha actualmente es java.util.Date,
        // por eso convertimos el rango.
        // =================================================

        ZoneId zona =
                ZoneId.systemDefault();

        Date desdeOrden =
                Date.from(
                        desde
                                .atZone(zona)
                                .toInstant()
                );

        Date hastaOrden =
                Date.from(
                        hasta
                                .atZone(zona)
                                .toInstant()
                );

        BigDecimal totalEjecutado =
                valorSeguro(
                        informeIpmRepository
                                .obtenerTotalEjecutadoPeriodo(
                                        desdeOrden,
                                        hastaOrden
                                )
                );


        // =================================================
        // FACTURADO
        //
        // Facturas emitidas dentro del período.
        // Las facturas ANULADAS no cuentan.
        // =================================================

        BigDecimal totalFacturado =
                valorSeguro(
                        facturaRepository
                                .obtenerTotalFacturadoPeriodo(
                                        desde,
                                        hasta
                                )
                );


        // =================================================
        // COBRADO REAL
        //
        // Se toma por fechaPago.
        // Puede incluir pagos de facturas de meses anteriores.
        // =================================================

        BigDecimal totalCobrado =
                valorSeguro(
                        pagoRepository
                                .obtenerTotalCobradoPeriodo(
                                        desde,
                                        hasta
                                )
                );


        // =================================================
        // EGRESOS
        //
        // Reutilizamos la lógica existente:
        //
        // gastos manuales
        // +
        // compras de productos
        //
        // No contamos nuevamente el consumo de inventario.
        // =================================================

        GastoResumenDto resumenGastos =
                gastoService
                        .obtenerResumenMensual(
                                anio,
                                mes
                        );

        BigDecimal totalGastosManuales =
                valorSeguro(
                        resumenGastos
                                .getTotalGastosManuales()
                );

        BigDecimal totalComprasProductos =
                valorSeguro(
                        resumenGastos
                                .getTotalComprasProductos()
                );

        BigDecimal totalEgresos =
                valorSeguro(
                        resumenGastos
                                .getTotalSalidaCaja()
                );


        // =================================================
        // FLUJO REAL DE CAJA
        //
        // Únicamente:
        //
        // dinero realmente cobrado
        // -
        // dinero realmente gastado
        // =================================================

        BigDecimal flujoReal =
                totalCobrado.subtract(
                        totalEgresos
                );


        // =================================================
        // CARTERA ACTUAL
        //
        // IMPORTANTE:
        //
        // Esto NO depende del mes seleccionado.
        //
        // Representa cuánto dinero está pendiente de cobro
        // actualmente en todas las facturas activas.
        // =================================================

        BigDecimal totalPorCobrar =
                BigDecimal.ZERO;

        BigDecimal carteraVencida =
                BigDecimal.ZERO;

        int facturasPendientes = 0;
        int facturasVencidas = 0;

        LocalDate hoy =
                LocalDate.now();

        List<Factura> facturas =
                facturaRepository.findAll();


        for (Factura factura : facturas) {

            // ---------------------------------------------
            // Factura anulada: no forma parte de cartera
            // ---------------------------------------------

            if (
                    factura.getEstadoFactura() != null
                            &&
                            "ANULADA".equalsIgnoreCase(
                                    factura.getEstadoFactura()
                            )
            ) {
                continue;
            }


            // ---------------------------------------------
            // Facturas históricas sin valor económico
            // ---------------------------------------------

            BigDecimal totalFactura =
                    valorSeguro(
                            factura.getTotalFactura()
                    );

            if (
                    totalFactura.compareTo(
                            BigDecimal.ZERO
                    ) <= 0
            ) {
                continue;
            }


            // ---------------------------------------------
            // Total cobrado acumulado de esa factura
            // ---------------------------------------------

            BigDecimal cobradoFactura =
                    valorSeguro(
                            pagoRepository
                                    .obtenerTotalCobrado(
                                            factura.getId()
                                    )
                    );


            // ---------------------------------------------
            // Saldo
            // ---------------------------------------------

            BigDecimal saldo =
                    totalFactura.subtract(
                            cobradoFactura
                    );


            // Protección ante datos históricos/inconsistentes.
            if (
                    saldo.compareTo(
                            BigDecimal.ZERO
                    ) <= 0
            ) {
                continue;
            }


            // ---------------------------------------------
            // Existe saldo pendiente
            // ---------------------------------------------

            totalPorCobrar =
                    totalPorCobrar.add(
                            saldo
                    );

            facturasPendientes++;


            // ---------------------------------------------
            // Revisar vencimiento
            // ---------------------------------------------

            LocalDate fechaVencimiento =
                    factura.getFechaVencimiento();

            if (
                    fechaVencimiento != null
                            &&
                            fechaVencimiento.isBefore(hoy)
            ) {

                carteraVencida =
                        carteraVencida.add(
                                saldo
                        );

                facturasVencidas++;
            }
        }


        // =================================================
        // RESPUESTA
        // =================================================

        return FinanzasResumenDto
                .builder()

                .anio(anio)
                .mes(mes)

                .totalEjecutado(
                        totalEjecutado
                )

                .totalFacturado(
                        totalFacturado
                )

                .totalCobrado(
                        totalCobrado
                )

                .totalEgresos(
                        totalEgresos
                )

                .flujoReal(
                        flujoReal
                )

                .totalPorCobrar(
                        totalPorCobrar
                )

                .carteraVencida(
                        carteraVencida
                )

                .facturasPendientes(
                        facturasPendientes
                )

                .facturasVencidas(
                        facturasVencidas
                )

                .totalGastosManuales(
                        totalGastosManuales
                )

                .totalComprasProductos(
                        totalComprasProductos
                )

                .build();
    }


    // =====================================================
    // VALIDAR PERÍODO
    // =====================================================

    private void validarPeriodo(
            Integer anio,
            Integer mes
    ) {

        if (
                anio == null
                        ||
                        mes == null
        ) {

            throw new IllegalArgumentException(
                    "El año y el mes son obligatorios"
            );
        }


        if (
                mes < 1
                        ||
                        mes > 12
        ) {

            throw new IllegalArgumentException(
                    "El mes debe estar entre 1 y 12"
            );
        }


        if (
                anio < 2000
                        ||
                        anio > 2100
        ) {

            throw new IllegalArgumentException(
                    "El año no es válido"
            );
        }
    }


    // =====================================================
    // BIGDECIMAL SEGURO
    // =====================================================

    private BigDecimal valorSeguro(
            BigDecimal valor
    ) {

        return valor != null
                ? valor
                : BigDecimal.ZERO;
    }
}