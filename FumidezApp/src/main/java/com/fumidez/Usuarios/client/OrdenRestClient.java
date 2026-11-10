package com.fumidez.Usuarios.client;

import com.fumidez.Usuarios.dto.OrdenDto;

import java.util.List;

public interface OrdenRestClient {

    List<OrdenDto> findByIdUsuario(Integer id) ;


}
