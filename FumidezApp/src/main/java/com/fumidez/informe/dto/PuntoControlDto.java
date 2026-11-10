package com.fumidez.informe.dto;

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

    private String observacionBase;

    private Boolean tipoIdentificadorCordon;

    private Boolean activo;
}