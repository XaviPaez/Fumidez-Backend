package com.fumidez.informe.client;

import com.fumidez.informe.dto.FormularioIpmDto;
import com.fumidez.informe.dto.PlagaDto;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface PlagasRestClient {
    //Crear metodo que traiga formularios por idInforme
    List<PlagaDto> findByIdInforme(Integer id);

    ResponseEntity<String> createList(List<PlagaDto> plagas);

}
