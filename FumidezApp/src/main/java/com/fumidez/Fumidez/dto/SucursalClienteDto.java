package com.fumidez.Fumidez.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SucursalClienteDto {

    private Integer id;

    private Integer clienteId;

    private String nombre;

    private String direccion;

    private String personaContacto;

    private String correoContacto;

    private String telefonoContacto;

    private Boolean activa;
}