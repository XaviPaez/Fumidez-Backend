package com.fumidez.Desratizacion.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class PuntoControlDto {

    private Integer id;

    private Integer clienteId;

    private Integer sucursalId;

    private Integer numeroPunto;

    private String ubicacion;

    private String observaciones;

    private Boolean tipoIdentificadorCordon;

    private String csp;

    private Boolean activo;
}