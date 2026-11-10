package com.fumidez.finanzas.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class FinanzasResumenDto {

    // Período consultado
    private Integer anio;
    private Integer mes;

    // =====================================================
    // OPERACIÓN
    // =====================================================

    // Valor de los servicios ejecutados durante el período
    private BigDecimal totalEjecutado;

    // =====================================================
    // FACTURACIÓN
    // =====================================================

    // Facturas emitidas durante el período
    private BigDecimal totalFacturado;

    // =====================================================
    // CAJA
    // =====================================================

    // Pagos realmente recibidos durante el período
    private BigDecimal totalCobrado;

    // Gastos manuales + compras de productos del período
    private BigDecimal totalEgresos;

    // Cobrado real - egresos reales
    private BigDecimal flujoReal;

    // =====================================================
    // CARTERA
    // =====================================================

    // Saldo actual pendiente de todas las facturas activas
    private BigDecimal totalPorCobrar;

    // Parte del saldo pendiente que ya está vencida
    private BigDecimal carteraVencida;

    // Facturas con saldo pendiente
    private Integer facturasPendientes;

    // Facturas vencidas con saldo pendiente
    private Integer facturasVencidas;

    // =====================================================
    // DETALLE DE EGRESOS
    // =====================================================

    private BigDecimal totalGastosManuales;

    private BigDecimal totalComprasProductos;
}