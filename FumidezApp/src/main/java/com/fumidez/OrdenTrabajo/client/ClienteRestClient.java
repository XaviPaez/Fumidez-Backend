package com.fumidez.OrdenTrabajo.client;

import com.fumidez.OrdenTrabajo.dto.ClienteDto;


public interface ClienteRestClient {
    ClienteDto findById(Integer id);
}

