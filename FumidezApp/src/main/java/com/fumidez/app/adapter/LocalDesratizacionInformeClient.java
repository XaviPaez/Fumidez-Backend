package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Desratizacion.client.InformeRestClient;
import com.fumidez.Desratizacion.dto.InformeDto;
import com.fumidez.informe.repository.InformeIpmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalDesratizacionInformeClient implements InformeRestClient {
    private final InformeIpmRepository informeRepository;
    private final ObjectMapper objectMapper;

    @Override
    public InformeDto findById(Integer id) {
        return informeRepository.findById(id)
                .map(informe -> objectMapper.convertValue(informe, InformeDto.class))
                .orElse(null);
    }
}
