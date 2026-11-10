package com.fumidez.Fumidez.db;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "sucursal_cliente")
@Data
@ToString
public class SucursalCliente {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "sucursal_cliente_id_seq"
    )
    @SequenceGenerator(
            name = "sucursal_cliente_id_seq",
            sequenceName = "sucursal_cliente_id_seq",
            allocationSize = 1
    )
    private Integer id;

    @Column(name = "cliente_id", nullable = false)
    private Integer clienteId;

    @Column(nullable = false)
    private String nombre;

    private String direccion;

    @Column(name = "persona_contacto")
    private String personaContacto;

    @Column(name = "correo_contacto")
    private String correoContacto;

    @Column(name = "telefono_contacto")
    private String telefonoContacto;

    @Column(nullable = false)
    private Boolean activa = true;
}