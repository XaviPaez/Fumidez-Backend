package com.fumidez.Fumidez.cliente;

import com.fumidez.Fumidez.dto.ordenDto;

import java.util.List;


public interface OrdenRestClient {

    List<ordenDto> findByIdCliente(Integer id) ;


}
