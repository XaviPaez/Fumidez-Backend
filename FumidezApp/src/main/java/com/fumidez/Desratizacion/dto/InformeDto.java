package com.fumidez.Desratizacion.dto;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
public class InformeDto {

    private Integer id;
    private String numFactura;
    private String observacion;
    private String procedimineto;
    private String recomendaciones;
    private String concurrencia;
    private String frecuencia;
    private BigDecimal precio;
}
