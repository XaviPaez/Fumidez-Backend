package com.fumidez.producto.dto;

import com.fumidez.producto.enums.UnidadMedida;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
public class ProductoDto {
    private Integer id;

    private String nombre;

    private BigDecimal cantidad;

    private UnidadMedida unidadMedida;

    private BigDecimal precio;

    private ProveedorDto proveedor;
}
