package com.fumidez.OrdenTrabajo.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UsuarioDto {
    private Integer id;
    private String tipo;
    private String constrasenia;
    private String nombre;
    private String correo;
    private String nCuenta;
    private String ruc;
    private String direccion;
    private String telefono;

}
