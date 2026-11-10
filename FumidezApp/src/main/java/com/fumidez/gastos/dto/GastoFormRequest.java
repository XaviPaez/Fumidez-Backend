package com.fumidez.gastos.dto;

import com.fumidez.gastos.enums.CategoriaGasto;
import com.fumidez.gastos.enums.FormaPago;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Data
public class GastoFormRequest {

    private BigDecimal monto;

    private CategoriaGasto categoria;

    private String descripcion;

    private FormaPago formaPago;

    private Integer idOrden;

    private Boolean operativo;

    private MultipartFile comprobante;
}