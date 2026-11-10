package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.plaga.client.ProductoRestClient;
import com.fumidez.plaga.dto.ProductoDto;
import com.fumidez.producto.repository.ProductoRepository;
import com.fumidez.producto.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalPlagaProductoClient implements ProductoRestClient {
    private final ProductoRepository productoRepository;
    private final ProductoService productoService;
    private final ObjectMapper objectMapper;

    @Override
    public ProductoDto findById(Integer id) {

        System.out.println(">>> LocalPlagaProductoClient.findById ID = " + id);

        var productoOpt = productoRepository.findById(id);

        System.out.println(">>> Producto encontrado = " + productoOpt.isPresent());

        if (productoOpt.isEmpty()) {
            return null;
        }

        ProductoDto dto =
                objectMapper.convertValue(
                        productoOpt.get(),
                        ProductoDto.class
                );

        System.out.println(">>> Producto DTO = " + dto);

        return dto;
    }

    @Override
    public void descontarStock(ProductoDto dto) {
        productoService.descontarStock(dto.getId(), dto.getCantidad());
    }

    @Override
    public void devolverStock(ProductoDto dto) {
        productoService.devolverStock(dto.getId(), dto.getCantidad());
    }
}
