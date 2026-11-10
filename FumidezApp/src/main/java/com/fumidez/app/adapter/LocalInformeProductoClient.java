package com.fumidez.app.adapter;

import com.fumidez.informe.client.ProductoRestClient;
import com.fumidez.informe.dto.ProductoDto;
import com.fumidez.producto.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalInformeProductoClient implements ProductoRestClient {
    private final ProductoService productoService;

    @Override
    public void descontarStock(ProductoDto dto) {
        productoService.descontarStock(dto.getId(), dto.getCantidad());
    }

    @Override
    public void devolverStock(ProductoDto dto) {
        productoService.devolverStock(dto.getId(), dto.getCantidad());
    }
}
