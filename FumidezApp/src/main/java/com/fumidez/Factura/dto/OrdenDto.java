package com.fumidez.Factura.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;

@Data
@ToString
public class OrdenDto {

    private Integer id;
    private Date fecha;
    private LocalTime hora;
    private String numeroOrden;
    private String descripcion;
    private String area;
    UsuarioDto usuario;
    ClienteDto cliente;
    private List<ServicioDto> servicios;  // Añadir los servicios

}
