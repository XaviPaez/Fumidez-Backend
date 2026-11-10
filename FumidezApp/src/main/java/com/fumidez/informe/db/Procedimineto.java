package com.fumidez.informe.db;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "procedimineto")
@Data
@ToString
public class Procedimineto {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "proce_id_seq")
    @SequenceGenerator(name = "proce_id_seq", sequenceName = "proce_id_seq", allocationSize = 1)
    private Integer id;
    private Integer tipoProcedimiento;
    @ManyToOne
    @JoinColumn(name = "informe_procedimineto_id", nullable = true)
    //@JsonIgnoreProperties({"procediminetos"})
    @JsonBackReference
    private InformeIpm informeIpm;
}
