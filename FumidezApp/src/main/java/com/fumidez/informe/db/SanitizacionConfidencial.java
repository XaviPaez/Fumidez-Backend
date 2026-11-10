package com.fumidez.informe.db;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "sanitizacion_confidencial")
@Data
@ToString
public class SanitizacionConfidencial {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sani_id_seq")
    @SequenceGenerator(name = "sani_id_seq", sequenceName = "sani_id_seq", allocationSize = 1)
    private Integer id;

    private Integer areaInterna;
    private Integer areaExterna;

    private Integer areaOpc1;
    private Integer areaOpc2;
    private String areaNombreOpc1;
    private String areaNombreOpc2;

    @OneToOne
    @JoinColumn(name = "informe_sanitizacion_id", nullable = true) // Asegúrate de que la columna coincida
    //@JsonIgnoreProperties({"sanitizacionConfidencial"}) // Cambia a sanitizacionConfidencial
    @JsonBackReference
    private InformeIpm informeIpm;
}
