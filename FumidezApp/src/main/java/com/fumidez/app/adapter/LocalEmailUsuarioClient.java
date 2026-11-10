package com.fumidez.app.adapter;

import com.fumidez.Email.client.UsuarioRestClient;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalEmailUsuarioClient implements UsuarioRestClient {
    private final UsuarioRepository usuarioRepository;

    @Override
    public Boolean verificarCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo) != null;
    }

    @Override
    public Boolean crearToken(String token, String correo) {
        var usuario = usuarioRepository.findByCorreo(correo);
        if (usuario == null) return false;
        usuario.setResetToken(token);
        usuarioRepository.save(usuario);
        return true;
    }
}
