package com.distribuida.almacenamiento.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FotoResponseDto {

    private Integer id;
    private String nombre;
    private Integer idInforme;
    private String mimeType;
    private String pieImagen;
    private String contenidoUrl;
}