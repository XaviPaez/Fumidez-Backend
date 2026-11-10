package com.fumidez.OrdenTrabajo.client;

import com.fumidez.OrdenTrabajo.dto.UsuarioDto;


public interface UsuarioRestClient {
    UsuarioDto findById(Integer id);
}

