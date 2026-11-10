package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PortalInformeDto {

    private Integer id;

    private String numFactura;

    private String observacion;

    private String recomendaciones;

    private String frecuencia;

    private BigDecimal precio;

    private String tiempo;

    private Integer idOrden;
}