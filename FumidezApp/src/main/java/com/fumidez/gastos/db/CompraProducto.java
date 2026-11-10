package com.fumidez.gastos.db;

import com.fumidez.gastos.enums.FormaPago;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "compra_producto")
@Data
public class CompraProducto {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "compra_producto_id_seq"
    )
    @SequenceGenerator(
            name = "compra_producto_id_seq",
            sequenceName = "compra_producto_id_seq",
            allocationSize = 1
    )
    private Integer id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private Integer idProducto;

    private Integer idProveedor;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cantidad;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal costoUnitario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoTotal;

    // Factura, nota de venta, comprobante, etc.
    private String numeroDocumento;

    // Forma de pago
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FormaPago formaPago;

    // Usuario que registró la compra
    private Integer idUsuario;

    // Archivo del comprobante
    private String comprobanteStorageKey;

    private String comprobanteNombre;

    private String comprobanteMimeType;

    @Column(length = 500)
    private String observacion;
    private Integer idOrden;
}