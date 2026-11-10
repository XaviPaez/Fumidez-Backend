package com.fumidez.informe.dto;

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

    private String estado;

    // IMPORTANTE:
    // Permite saber si la orden pertenece a una sucursal.
    private Integer idSucursal;

    private UsuarioDto usuario;

    // Desde aquí obtendremos cliente.getId()
    private ClienteDto cliente;

    private List<ServicioDto> servicios;

    private String firmaCliente;

    private java.time.LocalDateTime fechaFirma;
}