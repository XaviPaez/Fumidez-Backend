package com.fumidez.gastos.db;

import com.fumidez.gastos.enums.CategoriaGasto;
import com.fumidez.gastos.enums.FormaPago;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gasto")
@Data
public class Gasto {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "gasto_id_seq"
    )
    @SequenceGenerator(
            name = "gasto_id_seq",
            sequenceName = "gasto_id_seq",
            allocationSize = 1
    )
    private Integer id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CategoriaGasto categoria;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FormaPago formaPago;

    /*
     * Orden relacionada con el gasto.
     * Puede ser null porque existen gastos generales
     * que no pertenecen a un trabajo específico.
     */
    private Integer idOrden;

    /*
     * Usuario que registró el gasto.
     * Este valor lo asignará el backend desde el JWT.
     */
    @Column(nullable = false)
    private Integer idUsuario;

    /*
     * Comprobante opcional.
     * Lo conectaremos con StorageService después.
     */
    private String comprobanteStorageKey;

    private String comprobanteNombre;

    private String comprobanteMimeType;

    /*
     * Permite identificar si el gasto es directamente
     * atribuible a una operación/trabajo.
     */
    @Column(nullable = false)
    private Boolean operativo = false;
}