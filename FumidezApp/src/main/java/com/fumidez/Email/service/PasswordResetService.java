package com.fumidez.Email.service;

import com.fumidez.Email.client.UsuarioRestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private UsuarioRestClient usuarioRestClient;

    @Autowired
    private EmailService emailService;

    public void sendPasswordResetLink(String correo) {
        Boolean usuario = usuarioRestClient.verificarCorreo(correo);
        if (usuario) {
            String token = UUID.randomUUID().toString();
            Boolean tokenCreado = usuarioRestClient.crearToken(token, correo);
            if (tokenCreado) {
                String resetLink = "http://localhost:5173/#/cambiar_contrasenia/" + correo + "/" + token;
                emailService.sendPasswordResetEmail(correo, resetLink);
            }
        } else {
            throw new RuntimeException("Usuario no encontrado con el correo: " + correo);
        }
    }
}
