package com.fumidez.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class PortalFacturaDto {

    private Integer id;

    private String nombreCliente;

    private BigDecimal totalFactura;

    private LocalDateTime fechaEmision;

    private LocalDate fechaVencimiento;

    private String estadoFactura;

    private List<PortalFacturaArchivoDto> archivos;
}
