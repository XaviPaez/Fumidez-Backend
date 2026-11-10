package com.fumidez.Factura.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class FacturaDto {

    private Integer id;

    private String estadoFactura;

    private Integer idOrden;

    private String nombreCliente;

    private String nombreUsuario;

    /*
     * Fecha de la orden.
     * Se conserva porque ya la utiliza el flujo actual.
     */
    private Date fecha;

    private List<FacturaArchivoDto> archivos;


    // =========================================
    // INFORMACIÓN FINANCIERA
    // =========================================

    /*
     * Valor formal que se factura al cliente.
     *
     * No confundir con InformeIpm.precio:
     *
     * Informe.precio  = valor del servicio ejecutado
     * Factura.total   = valor formalmente facturado
     */
    private BigDecimal totalFactura;


    /*
     * Fecha/hora en la que se emitió o registró
     * la factura.
     */
    private LocalDateTime fechaEmision;


    /*
     * Fecha máxima esperada para recibir el pago.
     */
    private LocalDate fechaVencimiento;
}