package com.fumidez.Usuarios.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;

    private Integer id;

    private String tipo;

    private String nombre;

    private String correo;

    private String nCuenta;

    private String ruc;

    private String direccion;

    private String telefono;

    // NUEVO
    private Integer clienteId;
}