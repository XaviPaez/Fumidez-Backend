package com.fumidez.OrdenTrabajo.db;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "servicio")
@Data
@ToString
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String tipoServicio;

    // Relación opcional con OrdenTrabajo
    @ManyToOne
    @JoinColumn(name = "orden_trabajo_id", nullable = true)  // nullable=true permite que no esté asociada
    @JsonIgnoreProperties({"servicios"})
    private OrdenTrabajo ordenTrabajo;
}
