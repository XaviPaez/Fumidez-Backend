package com.fumidez.plaga.client;

import com.fumidez.plaga.dto.ProductoDto;

import java.util.List;

public interface ProductoRestClient {
    ProductoDto findById(Integer id);
    void descontarStock(ProductoDto dto);

    void devolverStock(ProductoDto dto);
}
