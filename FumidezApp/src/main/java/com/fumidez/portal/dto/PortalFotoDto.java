package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PortalFotoDto {

    private Integer id;

    private String nombre;

    private String mimeType;

    private String pieImagen;

    private String contenidoUrl;
}