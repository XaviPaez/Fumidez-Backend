package com.fumidez.gastos.dto;

import com.fumidez.gastos.enums.FormaPago;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Data
public class CompraProductoRequest {

    private Integer idProducto;

    private Integer idProveedor;

    private BigDecimal cantidad;

    private BigDecimal costoUnitario;

    private String numeroDocumento;

    private String observacion;

    private FormaPago formaPago;

    private MultipartFile comprobante;
    private Integer idOrden;
}