package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalTime;
import java.util.Date;

@Data
@AllArgsConstructor
public class PortalOrdenDto {

    private Integer id;

    private Date fecha;

    private LocalTime hora;

    private LocalTime horaFin;

    private String numeroOrden;

    private String descripcion;

    private String area;

    private String estado;

    private Boolean firmadaCliente;

    private Boolean firmadaAdmin;
}