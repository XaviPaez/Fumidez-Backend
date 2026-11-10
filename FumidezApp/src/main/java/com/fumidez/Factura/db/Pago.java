package com.fumidez.Factura.db;

import com.fumidez.gastos.enums.FormaPago;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago")
@Data
@ToString(exclude = "factura")
public class Pago {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "pago_id_seq"
    )
    @SequenceGenerator(
            name = "pago_id_seq",
            sequenceName = "pago_id_seq",
            allocationSize = 1
    )
    private Integer id;


    // =========================================
    // FACTURA
    // =========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factura", nullable = false)
    private Factura factura;


    // =========================================
    // INFORMACIÓN DEL COBRO
    // =========================================

    @Column(nullable = false)
    private LocalDateTime fechaPago;


    @Column(
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal monto;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FormaPago formaPago;


    /*
     * Ejemplo:
     * número de transferencia,
     * número de depósito,
     * referencia bancaria, etc.
     */
    @Column(length = 100)
    private String numeroComprobante;


    // =========================================
    // COMPROBANTE / ARCHIVO
    // =========================================

    /*
     * Usaremos el mismo StorageService que ya
     * tenemos para facturas, gastos y compras.
     */
    private String comprobanteStorageKey;

    private String comprobanteNombre;

    private String comprobanteMimeType;


    // =========================================
    // AUDITORÍA
    // =========================================

    /*
     * Usuario del sistema que registró el cobro.
     */
    private Integer idUsuario;


    @Column(length = 500)
    private String observacion;
}