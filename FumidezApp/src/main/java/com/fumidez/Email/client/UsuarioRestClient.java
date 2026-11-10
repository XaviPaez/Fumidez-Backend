package com.fumidez.Email.client;


import java.util.List;

public interface UsuarioRestClient {

    public Boolean verificarCorreo(String correo);
    public Boolean crearToken(String token, String correo);


    }
