package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
public class PortalAgendaDto {

    private Integer id;

    private LocalDate fecha;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    private String titulo;

    private String descripcion;

    private String estado;

    private Integer ordenTrabajoId;

}
