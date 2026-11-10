package com.fumidez.plaga.db;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Entity
@Table(name = "plaga")
@Data
@ToString
public class Plaga {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "plaga_id_seq")
    @SequenceGenerator(name = "plaga_id_seq", sequenceName = "plaga_id_seq", allocationSize = 1)
    private Integer id;
    private String tipoPlaga;
    private Integer informeId;

    @OneToMany(mappedBy = "plaga",cascade=CascadeType.ALL,fetch = FetchType.LAZY)
    private List<CantidadProductoPlaga> cantidadProductoPlaga;
}
