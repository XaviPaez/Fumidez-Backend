package com.fumidez.Factura.dto;

import com.fumidez.gastos.enums.FormaPago;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PagoRequest {

    private Integer idFactura;

    private LocalDateTime fechaPago;

    private BigDecimal monto;

    private FormaPago formaPago;

    private String numeroComprobante;

    private String observacion;
}