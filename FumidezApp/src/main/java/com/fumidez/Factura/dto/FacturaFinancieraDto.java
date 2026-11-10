package com.fumidez.Factura.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class FacturaFinancieraDto {

    private Integer idFactura;

    private Integer idOrden;

    private String nombreCliente;

    private LocalDateTime fechaEmision;

    private LocalDate fechaVencimiento;

    private String estadoFactura;


    // =========================================
    // VALORES
    // =========================================

    private BigDecimal totalFactura = BigDecimal.ZERO;

    private BigDecimal totalCobrado = BigDecimal.ZERO;

    private BigDecimal saldoPendiente = BigDecimal.ZERO;


    // =========================================
    // CARTERA
    // =========================================

    private boolean vencida;

    private Long diasVencida;


    // =========================================
    // PAGOS
    // =========================================

    private List<PagoDto> pagos = new ArrayList<>();
}