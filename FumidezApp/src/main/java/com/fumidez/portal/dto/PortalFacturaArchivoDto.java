package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PortalFacturaArchivoDto {

    private Integer id;

    private String nombreArchivo;

    private String tipoArchivo;

    private Long tamanioArchivo;
}
