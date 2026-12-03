package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import com.fumidez.informe.client.OrdenRestClient;
import com.fumidez.informe.dto.ClienteDto;
import com.fumidez.informe.dto.OrdenDto;
import com.fumidez.informe.dto.UsuarioDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class LocalInformeOrdenClient implements OrdenRestClient {

    private final OrdenRepository ordenRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public OrdenDto findById(Integer id) {

        return ordenRepository.findById(id)
                .map(orden -> {

                    // Datos propios de la orden
                    OrdenDto ordenDto =
                            objectMapper.convertValue(
                                    orden,
                                    OrdenDto.class
                            );

                    // =====================================================
                    // CLIENTE
                    // =====================================================

                    if (orden.getIdClientes() != null) {

                        ClienteDto clienteDto =
                                clienteRepository
                                        .findById(
                                                orden.getIdClientes()
                                        )
                                        .map(cliente ->
                                                objectMapper.convertValue(
                                                        cliente,
                                                        ClienteDto.class
                                                )
                                        )
                                        .orElse(null);

                        ordenDto.setCliente(clienteDto);
                    }

                    // =====================================================
                    // USUARIO
                    // =====================================================

                    if (orden.getIdUsuarios() != null) {

                        UsuarioDto usuarioDto =
                                usuarioRepository
                                        .findById(
                                                orden.getIdUsuarios()
                                        )
                                        .map(usuario ->
                                                objectMapper.convertValue(
                                                        usuario,
                                                        UsuarioDto.class
                                                )
                                        )
                                        .orElse(null);

                        ordenDto.setUsuario(usuarioDto);
                    }

                    return ordenDto;
                })
                .orElse(null);
    }
}