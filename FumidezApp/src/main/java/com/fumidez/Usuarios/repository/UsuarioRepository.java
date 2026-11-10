package com.fumidez.Usuarios.repository;

import com.fumidez.Usuarios.db.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Usuario findByCorreo(String correo);
    Usuario findByResetToken(String resetToken);

}
