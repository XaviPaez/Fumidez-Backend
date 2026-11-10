package com.fumidez.Factura.client;


import com.fumidez.Factura.dto.OrdenDto;

public interface OrdenRestClient {
    OrdenDto findById(Integer id);
}
