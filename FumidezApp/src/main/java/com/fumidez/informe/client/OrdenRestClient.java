package com.fumidez.informe.client;

import com.fumidez.informe.dto.OrdenDto;

public interface OrdenRestClient {
    OrdenDto findById(Integer id);
}
