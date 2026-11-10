package com.fumidez.informe.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SanitizacionConfidencialDto {

    private Integer id;
    private Integer areaInterna;
    private Integer areaExterna;
    private Integer areaOpc1;
    private Integer areaOpc2;
    private String areaNombreOpc1;
    private String areaNombreOpc2;

    private Integer idInforme;

}
