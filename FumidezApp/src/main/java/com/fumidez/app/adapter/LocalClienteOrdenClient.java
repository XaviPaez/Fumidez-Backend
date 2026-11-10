package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Fumidez.cliente.OrdenRestClient;
import com.fumidez.Fumidez.dto.ordenDto;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LocalClienteOrdenClient implements OrdenRestClient {
    private final OrdenRepository ordenRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<ordenDto> findByIdCliente(Integer id) {
        return ordenRepository.findByIdClientes(id).stream()
                .map(orden -> objectMapper.convertValue(orden, ordenDto.class))
                .toList();
    }
}
