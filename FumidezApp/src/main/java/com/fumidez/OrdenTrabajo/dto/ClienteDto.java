package com.fumidez.OrdenTrabajo.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class ClienteDto {

    private Integer id;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private String personaEncargada;
    private String ruc;
}
