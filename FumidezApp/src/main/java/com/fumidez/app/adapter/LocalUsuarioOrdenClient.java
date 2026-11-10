package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import com.fumidez.Usuarios.client.OrdenRestClient;
import com.fumidez.Usuarios.dto.OrdenDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LocalUsuarioOrdenClient implements OrdenRestClient {
    private final OrdenRepository ordenRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<OrdenDto> findByIdUsuario(Integer id) {
        return ordenRepository.findByIdUsuarios(id).stream()
                .map(orden -> objectMapper.convertValue(orden, OrdenDto.class))
                .toList();
    }
}
