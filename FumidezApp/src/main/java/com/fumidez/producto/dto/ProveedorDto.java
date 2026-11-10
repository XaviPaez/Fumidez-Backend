package com.fumidez.producto.dto;

import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class ProveedorDto {
    Integer id;
    String nombre;
    String direccion;
    String n_cuenta;
    List<ProductoDto> productos;
}
