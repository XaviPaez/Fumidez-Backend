package com.fumidez.informe.client;

import com.fumidez.informe.dto.FormularioIpmDto;
import com.fumidez.informe.dto.OrdenDto;
import com.fumidez.informe.dto.PlagaDto;

import java.util.List;

public interface FormulariosRestClient {
    //Crear metodo que traiga formularios por idInforme
    List<FormularioIpmDto> findByIdInforme(Integer id);
}
