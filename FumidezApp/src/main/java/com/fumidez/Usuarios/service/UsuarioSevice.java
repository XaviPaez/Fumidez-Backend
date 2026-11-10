package com.fumidez.Usuarios.service;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
public class UsuarioSevice{
    @Autowired
    private UsuarioRepository usuarioRepository;

    public Usuario actualizarUsuario(String correo, Usuario datosActualizados) {
        // Buscar el usuario por correo
        Usuario usuarioExistente = usuarioRepository.findByCorreo(correo);

        if (usuarioExistente != null) {
            // Actualizar los datos
            usuarioExistente.setContrasenia (datosActualizados.getContrasenia());

            // Guardar los cambios
            return usuarioRepository.save(usuarioExistente);
        } else {
            throw new EntityNotFoundException("Usuario no encontrado con el correo: " + correo);
        }
    }

}
