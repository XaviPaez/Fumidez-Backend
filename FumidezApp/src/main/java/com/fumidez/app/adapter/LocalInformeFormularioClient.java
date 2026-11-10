package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Desratizacion.repository.FormularioRepository;
import com.fumidez.informe.client.FormulariosRestClient;
import com.fumidez.informe.dto.FormularioIpmDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LocalInformeFormularioClient implements FormulariosRestClient {
    private final FormularioRepository formularioRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<FormularioIpmDto> findByIdInforme(Integer id) {
        return formularioRepository.findByInformeId(id).stream()
                .map(formulario -> objectMapper.convertValue(formulario, FormularioIpmDto.class))
                .toList();
    }
}
