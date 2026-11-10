package com.fumidez.informe.dto;

import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class PlagaDto {
    Integer id;
    String tipoPlaga;
    Integer informeId;
    List<CantidadProductoDto> cantidadProductoPlaga;
}
