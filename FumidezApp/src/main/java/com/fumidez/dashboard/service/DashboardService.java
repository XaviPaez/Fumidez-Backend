package com.fumidez.dashboard.service;

import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.repository.FacturaRepository;
import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.OrdenTrabajo.db.OrdenTrabajo;
import com.fumidez.OrdenTrabajo.enums.EstadoOrdenTrabajo;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import com.fumidez.dashboard.dto.DashboardDto;
import com.fumidez.dashboard.dto.OrdenMesDto;
import com.fumidez.dashboard.dto.ProductoStockDto;
import com.fumidez.dashboard.dto.ProximoServicioDto;
import com.fumidez.producto.db.Producto;
import com.fumidez.producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import com.fumidez.finanzas.dto.FinanzasResumenDto;
import com.fumidez.finanzas.service.FinanzasService;
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrdenRepository ordenRepository;
    private final FacturaRepository facturaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final FinanzasService finanzasService;
    public DashboardDto obtenerResumen() {

        List<OrdenTrabajo> ordenes =
                ordenRepository.findAll();

        List<Factura> facturas =
                facturaRepository.findAll();

        List<Producto> productos =
                productoRepository.findAll();

        LocalDate hoy =
                LocalDate.now();


        // =========================================
        // ÓRDENES DEL MES
        // =========================================

        long ordenesMes = ordenes.stream()
                .filter(orden ->
                        orden.getFecha() != null
                )
                .filter(orden -> {

                    LocalDate fechaOrden =
                            orden.getFecha()
                                    .toInstant()
                                    .atZone(
                                            ZoneId.systemDefault()
                                    )
                                    .toLocalDate();

                    return (
                            fechaOrden.getMonth()
                                    == hoy.getMonth()
                                    &&
                                    fechaOrden.getYear()
                                            == hoy.getYear()
                    );

                })
                .count();


        // =========================================
        // ÓRDENES PENDIENTES
        // =========================================

        long ordenesPendientes = ordenes.stream()
                .filter(orden ->
                        orden.getEstado()
                                == EstadoOrdenTrabajo.PENDIENTE
                )
                .count();


        // =========================================
        // CLIENTES
        // =========================================

        long clientes =
                clienteRepository.count();


        // =========================================
        // FACTURAS
        // =========================================

        long facturasPendientes = facturas.stream()
                .filter(factura ->
                        factura.getEstadoFactura() != null
                                &&
                                factura.getEstadoFactura()
                                        .equalsIgnoreCase(
                                                "PENDIENTE"
                                        )
                )
                .count();


        long facturasPagadas = facturas.stream()
                .filter(factura ->
                        factura.getEstadoFactura() != null
                                &&
                                factura.getEstadoFactura()
                                        .equalsIgnoreCase(
                                                "PAGADA"
                                        )
                )
                .count();


        // =========================================
        // STOCK BAJO
        // TEMPORAL: <= 5
        // Luego lo ajustaremos con Fumidez
        // =========================================

        BigDecimal limiteStockBajo =
                new BigDecimal("5");


        long productosStockBajo = productos.stream()
                .filter(producto ->
                        producto.getCantidad() != null
                                &&
                                producto.getCantidad()
                                        .compareTo(
                                                limiteStockBajo
                                        ) <= 0
                )
                .count();


        // =========================================
        // ÓRDENES POR MES
        // =========================================

        List<OrdenMesDto> ordenesPorMes =
                new ArrayList<>();


        for (
                int mes = 1;
                mes <= 12;
                mes++
        ) {

            final int numeroMes =
                    mes;


            long cantidad = ordenes.stream()
                    .filter(orden ->
                            orden.getFecha() != null
                    )
                    .map(orden ->
                            orden.getFecha()
                                    .toInstant()
                                    .atZone(
                                            ZoneId.systemDefault()
                                    )
                                    .toLocalDate()
                    )
                    .filter(fecha ->
                            fecha.getYear()
                                    == hoy.getYear()
                    )
                    .filter(fecha ->
                            fecha.getMonthValue()
                                    == numeroMes
                    )
                    .count();


            String nombreMes =
                    Month.of(mes)
                            .getDisplayName(
                                    TextStyle.SHORT,
                                    new Locale(
                                            "es",
                                            "ES"
                                    )
                            );


            ordenesPorMes.add(
                    new OrdenMesDto(
                            nombreMes,
                            cantidad
                    )
            );

        }


        // =========================================
        // PRÓXIMOS SERVICIOS
        // =========================================

        List<ProximoServicioDto> proximosServicios =
                ordenes.stream()

                        .filter(orden ->
                                orden.getFecha() != null
                        )

                        // No mostrar órdenes canceladas
                        .filter(orden ->
                                orden.getEstado()
                                        != EstadoOrdenTrabajo.CANCELADA
                        )

                        .filter(orden -> {

                            LocalDate fechaOrden =
                                    orden.getFecha()
                                            .toInstant()
                                            .atZone(
                                                    ZoneId.systemDefault()
                                            )
                                            .toLocalDate();

                            return !fechaOrden
                                    .isBefore(hoy);

                        })

                        .sorted(
                                Comparator.comparing(
                                        OrdenTrabajo::getFecha
                                )
                        )

                        .limit(5)

                        .map(orden -> {

                            String nombreCliente =
                                    "Cliente no disponible";


                            if (
                                    orden.getIdClientes()
                                            != null
                            ) {

                                nombreCliente =
                                        clienteRepository
                                                .findById(
                                                        orden.getIdClientes()
                                                )
                                                .map(
                                                        cliente ->
                                                                cliente.getNombre()
                                                )
                                                .orElse(
                                                        "Cliente no disponible"
                                                );

                            }


                            String estado =
                                    orden.getEstado() != null
                                            ? orden.getEstado().name()
                                            : "";


                            return new ProximoServicioDto(
                                    orden.getId(),
                                    orden.getNumeroOrden(),
                                    orden.getFecha(),
                                    orden.getHora(),
                                    nombreCliente,
                                    estado
                            );

                        })

                        .toList();


        // =========================================
        // PRODUCTOS CON STOCK CRÍTICO
        // TEMPORAL: <= 5
        // =========================================

        List<ProductoStockDto> productosStockCritico =
                productos.stream()

                        .filter(producto ->
                                producto.getCantidad() != null
                                        &&
                                        producto.getCantidad()
                                                .compareTo(
                                                        limiteStockBajo
                                                ) <= 0
                        )

                        .sorted(
                                Comparator.comparing(
                                        Producto::getCantidad
                                )
                        )

                        .map(producto ->
                                new ProductoStockDto(
                                        producto.getId(),
                                        producto.getNombre(),
                                        producto.getCantidad(),
                                        producto.getUnidadMedida()
                                                != null
                                                ? producto
                                                .getUnidadMedida()
                                                .name()
                                                : ""
                                )
                        )

                        .toList();


        // =========================================
// RESUMEN FINANCIERO DEL MES ACTUAL
// =========================================

        FinanzasResumenDto finanzas =
                finanzasService.obtenerResumenMensual(
                        hoy.getYear(),
                        hoy.getMonthValue()
                );
        // =========================================
        // RESPUESTA
        // =========================================

        return DashboardDto.builder()

                .ordenesMes(
                        ordenesMes
                )

                .ordenesPendientes(
                        ordenesPendientes
                )

                .clientes(
                        clientes
                )

                .facturasPendientes(
                        facturasPendientes
                )

                .facturasPagadas(
                        facturasPagadas
                )

                .productosStockBajo(
                        productosStockBajo
                )

                .ordenesPorMes(
                        ordenesPorMes
                )

                .proximosServicios(
                        proximosServicios
                )

                .productosStockCritico(
                        productosStockCritico
                ).finanzas(
                        finanzas
                )

                .build();
    }
}