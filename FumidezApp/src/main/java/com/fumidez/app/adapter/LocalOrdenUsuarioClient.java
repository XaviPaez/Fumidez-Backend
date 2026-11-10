package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.OrdenTrabajo.client.UsuarioRestClient;
import com.fumidez.OrdenTrabajo.dto.UsuarioDto;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalOrdenUsuarioClient implements UsuarioRestClient {
    private final UsuarioRepository usuarioRepository;
    private final ObjectMapper objectMapper;

    @Override
    public UsuarioDto findById(Integer id) {
        return usuarioRepository.findById(id)
                .map(usuario -> objectMapper.convertValue(usuario, UsuarioDto.class))
                .orElse(null);
    }
}
