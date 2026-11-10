package com.fumidez.Factura.dto;

import lombok.Data;

@Data
public class FacturaArchivoDto {

    private Integer id;

    private String nombreArchivo;

    private String nombreArchivoServidor;

    private String tipoArchivo;

    private Long tamanioArchivo;

}