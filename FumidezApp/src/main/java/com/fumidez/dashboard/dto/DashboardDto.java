package com.fumidez.dashboard.dto;

import com.fumidez.finanzas.dto.FinanzasResumenDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardDto {

    // =====================================================
    // OPERACIÓN
    // =====================================================

    private long ordenesMes;

    private long ordenesPendientes;

    private long clientes;


    // =====================================================
    // FACTURACIÓN
    // =====================================================

    private long facturasPendientes;

    private long facturasPagadas;


    // =====================================================
    // INVENTARIO
    // =====================================================

    private long productosStockBajo;


    // =====================================================
    // ANALÍTICA OPERATIVA
    // =====================================================

    private List<OrdenMesDto> ordenesPorMes;

    private List<ProximoServicioDto> proximosServicios;

    private List<ProductoStockDto> productosStockCritico;


    // =====================================================
    // RESUMEN FINANCIERO
    // =====================================================

    /*
     * Contiene:
     *
     * totalEjecutado
     * totalFacturado
     * totalCobrado
     * totalEgresos
     * flujoReal
     * totalPorCobrar
     * carteraVencida
     * facturasPendientes
     * facturasVencidas
     * totalGastosManuales
     * totalComprasProductos
     *
     * Reutilizamos FinanzasResumenDto para no duplicar
     * la lógica ni mantener dos modelos financieros.
     */
    private FinanzasResumenDto finanzas;
}