package com.distribuida.almacenamiento.dto;


import lombok.Data;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@ToString
public class FotoDto {

    private Integer id;
    private List<MultipartFile> fotos;
    private List<String> piesImagen;

}
