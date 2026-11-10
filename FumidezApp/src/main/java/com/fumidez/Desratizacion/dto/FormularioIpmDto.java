package com.fumidez.Desratizacion.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class FormularioIpmDto {

    private Integer id;
    private Boolean tipoIdentificadorCordon;
    private String consumo;
    private String ubicacion;
    private String observaciones;
    private Boolean reemplazoPegaCebo;
    private String csp;

}
