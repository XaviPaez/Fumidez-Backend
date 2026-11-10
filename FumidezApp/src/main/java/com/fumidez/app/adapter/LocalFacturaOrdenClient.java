package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Factura.client.OrdenRestClient;
import com.fumidez.Factura.dto.OrdenDto;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalFacturaOrdenClient implements OrdenRestClient {
    private final OrdenRepository ordenRepository;
    private final ObjectMapper objectMapper;

    @Override
    public OrdenDto findById(Integer id) {
        return ordenRepository.findById(id)
                .map(orden -> objectMapper.convertValue(orden, OrdenDto.class))
                .orElse(null);
    }
}
