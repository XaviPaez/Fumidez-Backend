package com.fumidez.bootstrap;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.enabled:false}")
    private boolean enabled;

    @Value("${app.bootstrap.admin.email:}")
    private String email;

    @Value("${app.bootstrap.admin.password:}")
    private String password;

    public AdminBootstrap(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (!enabled) {
            return;
        }

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {
            System.out.println("Bootstrap ADMIN omitido: faltan email o password.");
            return;
        }

        boolean existe = usuarioRepository.findAll()
                .stream()
                .anyMatch(u -> email.equalsIgnoreCase(u.getCorreo()));

        if (existe) {
            System.out.println("Bootstrap ADMIN omitido: el usuario ya existe.");
            return;
        }

        Usuario admin = new Usuario();
        admin.setTipo("ADMIN");
        admin.setNombre("Administrador");
        admin.setCorreo(email);
        admin.setContrasenia(passwordEncoder.encode(password));

        usuarioRepository.save(admin);

        System.out.println("Usuario ADMIN inicial creado correctamente.");
    }
}