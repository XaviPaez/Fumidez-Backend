package com.fumidez.Desratizacion.db;


import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "formulario_ipm")
@Data
@ToString
public class FormularioIPM {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Integer id;
    private Boolean tipoIdentificadorCordon;
    private String consumo;
    private String ubicacion;
    private String observaciones;
    private Boolean reemplazoPega;
    private Boolean reemplazoCebo;
    private String csp;

    private Integer informeId;

}
