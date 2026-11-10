package com.fumidez.producto.db;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fumidez.producto.enums.UnidadMedida;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Data
@ToString
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    // Stock disponible
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cantidad;

    @Enumerated(EnumType.STRING)
    @Column
    private UnidadMedida unidadMedida;

    // Campo existente
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    // Nuevo: costo promedio real del inventario
    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal costoPromedio = BigDecimal.ZERO;

    private Integer idProveedor;

    @ManyToOne
    @JoinColumn(name = "id_proveedor_producto", nullable = true)
    @JsonIgnoreProperties({"productos"})
    private Proveedor proveedor;
}