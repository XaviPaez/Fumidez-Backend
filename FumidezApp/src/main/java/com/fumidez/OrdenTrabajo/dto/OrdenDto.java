package com.fumidez.OrdenTrabajo.dto;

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

    private LocalTime horaFin;

    private String numeroOrden;

    private String descripcion;

    private String area;

    // Se mantiene String porque es lo que enviamos al frontend
    private String estado;
    // Sucursal donde se realizará el trabajo
    private Integer idSucursal;
    private UsuarioDto usuario;

    private ClienteDto cliente;

    private List<ServicioDto> servicios;
    private String firmaCliente;

    private java.time.LocalDateTime fechaFirma;

    private String firmaAdmin;

    private java.time.LocalDateTime fechaFirmaAdmin;
}