package com.fumidez.gastos.dto;

import com.fumidez.gastos.enums.CategoriaGasto;
import com.fumidez.gastos.enums.FormaPago;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GastoRequest {

    private BigDecimal monto;

    private CategoriaGasto categoria;

    private String descripcion;

    private FormaPago formaPago;

    // Opcional: gasto asociado a una orden
    private Integer idOrden;

    // true = gasto realizado durante una operación/trabajo
    // false = gasto general de la empresa
    private Boolean operativo;
}