package com.fumidez.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductoStockDto {
    private Integer id;
    private String nombre;
    private BigDecimal cantidad;
    private String unidadMedida;
}