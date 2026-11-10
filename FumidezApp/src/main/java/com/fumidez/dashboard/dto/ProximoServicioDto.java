package com.fumidez.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalTime;
import java.util.Date;

@Data
@AllArgsConstructor
public class ProximoServicioDto {
    private Integer idOrden;
    private String numeroOrden;
    private Date fecha;
    private LocalTime hora;
    private String cliente;
    private String estado;
}