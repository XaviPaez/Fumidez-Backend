package com.fumidez.gastos.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class GastoResumenDto {

    private Integer anio;

    private Integer mes;

    private BigDecimal totalGastosManuales;

    private BigDecimal totalComprasProductos;

    private BigDecimal totalSalidaCaja;

    private Integer cantidadGastosManuales;

    private Integer cantidadComprasProductos;

    private Map<String, BigDecimal> gastosPorCategoria;
}