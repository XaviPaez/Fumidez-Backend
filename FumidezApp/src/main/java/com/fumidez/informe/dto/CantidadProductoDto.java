package com.fumidez.informe.dto;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
public class CantidadProductoDto {
    Integer id;
    private BigDecimal cantidadProducto;
    ProductoDto productoDto;
}
