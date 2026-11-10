package com.fumidez.Usuarios.dto;

import lombok.*;

import java.util.List;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioDto {

    private Integer id;
    private String tipo;
    private String nombre;
    private String correo;
    private String nCuenta;
    private String ruc;
    private String direccion;
    private String telefono;
    List<OrdenDto> ordenes;
    private Integer clienteId;
}
