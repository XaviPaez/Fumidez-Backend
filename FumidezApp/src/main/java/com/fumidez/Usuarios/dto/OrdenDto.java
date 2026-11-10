package com.fumidez.Usuarios.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalTime;
import java.util.Date;

@Data
@ToString
public class OrdenDto {

    private Integer id;
    private Date fecha;
    private LocalTime hora;
    private String numeroOrden;
    private String descripcion;
    private String area;
}
