package com.fumidez.plaga.dto;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fumidez.plaga.db.CantidadProductoPlaga;
import com.fumidez.plaga.db.Plaga;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class PlagaDto {
    Integer id;
    String tipoPlaga;
    Integer informeId;

    private List<CantidadProductoDto> cantidadProductoPlaga;

    public static PlagaDto transformarDto(Plaga plaga) {
        PlagaDto plagaDto = new PlagaDto();
        plagaDto.tipoPlaga = plaga.getTipoPlaga();
        plagaDto.informeId = plaga.getInformeId();
        plagaDto.id = plaga.getId();
        return plagaDto;
    }
}
