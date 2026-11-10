package com.fumidez.plaga.db;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name = "cantidad_producto_plaga")
@Data
@ToString
public class CantidadProductoPlaga {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cant_id_seq")
    @SequenceGenerator(name = "cant_id_seq", sequenceName = "cant_id_seq", allocationSize = 1)
    private Integer id;

    private BigDecimal cantidadProducto;

    @ManyToOne()
    @JoinColumn(name = "canti_id_plaga")
    @JsonIgnoreProperties({"cantidadProductoPlaga"})
    private Plaga plaga;

    private Integer productoId;
}
