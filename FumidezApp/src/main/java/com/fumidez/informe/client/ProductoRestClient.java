package com.fumidez.informe.client;

import com.fumidez.informe.dto.ProductoDto;

public interface ProductoRestClient {

    void descontarStock(ProductoDto dto);

    void devolverStock(ProductoDto dto);

}
