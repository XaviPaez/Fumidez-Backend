package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.OrdenTrabajo.client.ClienteRestClient;
import com.fumidez.OrdenTrabajo.dto.ClienteDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalClienteClient implements ClienteRestClient {
    private final ClienteRepository clienteRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ClienteDto findById(Integer id) {
        return clienteRepository.findById(id)
                .map(cliente -> objectMapper.convertValue(cliente, ClienteDto.class))
                .orElse(null);
    }
}
