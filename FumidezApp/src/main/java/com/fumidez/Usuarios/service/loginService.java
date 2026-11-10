package com.fumidez.Usuarios.service;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.dto.Login;
import com.fumidez.Usuarios.dto.LoginResponse;

public interface loginService {

    LoginResponse loginUsuario(Login Login);
    Integer registerUser(Usuario usuario);
    Boolean cambiarContrasenia(String correoElectronico, String nuveaContrasenia);
}
