package com.fumidez.Usuarios.db;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "usuario")
@Data
@ToString
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String tipo;

    private String contrasenia;

    private String nombre;

    private String correo;

    private String nCuenta;

    private String ruc;

    private String direccion;

    private String telefono;

    private String resetToken;


    // =========================================
    // CLIENTE ASOCIADO
    // =========================================
    //
    // Solo se utilizará cuando:
    //
    // tipo = CLIENTE
    //
    // ADMIN y TECNICO pueden tenerlo null.
    //
    // Permite que varios usuarios pertenezcan
    // al mismo cliente/empresa.
    // =========================================

    @Column(name = "cliente_id")
    private Integer clienteId;
}