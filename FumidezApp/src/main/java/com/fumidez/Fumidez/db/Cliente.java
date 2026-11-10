package com.fumidez.Fumidez.db;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "cliente")
@Data
@ToString
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String personaEncargada;

    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private String ruc;


}
