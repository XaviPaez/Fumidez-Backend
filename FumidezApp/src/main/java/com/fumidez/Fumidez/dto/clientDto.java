package com.fumidez.Fumidez.dto;

import lombok.Data;
import lombok.ToString;

import java.util.List;
@Data
@ToString
public class clientDto {

    private Integer id;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private String ruc;
    private String personaEncargada;
    private List<ordenDto> ordenes;
}
