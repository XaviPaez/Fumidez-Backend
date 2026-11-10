package com.fumidez.Factura.db;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "factura")
@Data
@ToString(exclude = "archivos")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    // =========================================
    // SERVICIO / ORDEN
    // =========================================

    private Integer idOrden;

    private String nombreCliente;


    // =========================================
    // INFORMACIÓN FINANCIERA
    // =========================================

    /*
     * Valor formal facturado al cliente.
     *
     * Inicialmente puede tomar como referencia
     * el precio registrado en el Informe IPM,
     * pero se conserva como dato propio de la factura.
     */
    @Column(
            precision = 12,
            scale = 2
    )
    private BigDecimal totalFactura;


    /*
     * Momento en que se registra/emite la factura.
     */
    private LocalDateTime fechaEmision;


    /*
     * Fecha hasta la cual esperamos recibir el pago.
     *
     * Permitirá calcular posteriormente:
     * - por vencer
     * - vencida
     * - días de atraso
     * - antigüedad de cartera
     */
    private LocalDate fechaVencimiento;


    // =========================================
    // ESTADO
    // =========================================

    /*
     * Estados financieros que posteriormente
     * calcularemos según los cobros:
     *
     * PENDIENTE
     * PARCIAL
     * PAGADA
     * ANULADA
     */
    private String estadoFactura;


    // =========================================
    // ARCHIVOS
    // =========================================

    @OneToMany(
            mappedBy = "factura",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonManagedReference
    private List<FacturaArchivo> archivos =
            new ArrayList<>();
}