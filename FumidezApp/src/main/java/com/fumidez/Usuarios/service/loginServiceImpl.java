package com.fumidez.Usuarios.service;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.dto.Login;
import com.fumidez.Usuarios.dto.LoginResponse;
import com.fumidez.app.security.JwtService;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class loginServiceImpl implements  loginService{

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private IEncriptionService encriptionService;

    @Autowired
    private UsuarioSevice usuarioSevice;

    @Autowired
    private JwtService jwtService;

    @Override
    public LoginResponse loginUsuario(Login login) {

        Usuario usuario =
                this.usuarioRepository
                        .findByCorreo(
                                login.getEmail()
                        );

        if (
                usuario != null
                        &&
                        this.encriptionService
                                .verificarEncriptedText(
                                        usuario.getContrasenia(),
                                        login.getPassword()
                                )
        ) {

            System.out.println(
                    "El usuario con ID: "
                            + usuario.getId()
            );


            String token =
                    jwtService.createToken(
                            usuario.getId(),
                            usuario.getCorreo(),
                            usuario.getTipo()
                    );


            return LoginResponse.builder()

                    .token(
                            token
                    )

                    .id(
                            usuario.getId()
                    )

                    .tipo(
                            usuario.getTipo()
                    )

                    .nombre(
                            usuario.getNombre()
                    )

                    .correo(
                            usuario.getCorreo()
                    )

                    .ruc(
                            usuario.getRuc()
                    )

                    .nCuenta(
                            usuario.getNCuenta()
                    )

                    .direccion(
                            usuario.getDireccion()
                    )

                    .telefono(
                            usuario.getTelefono()
                    )

                    // NUEVO
                    .clienteId(
                            usuario.getClienteId()
                    )

                    .build();

        } else {

            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas"
            );
        }
    }
    @Override
    public Integer registerUser(Usuario usuario) {

        usuario.setContrasenia(this.encriptionService.encriptPass(usuario.getContrasenia()));
        usuarioRepository.save(usuario);
        System.out.println("Crear Usuario: " + usuario.getId());

        return usuario.getId();
    }


    @Override
    public Boolean cambiarContrasenia(String correoElectronico, String nuveaContrasenia) {
        try {
            Usuario usuario=this.usuarioRepository.findByCorreo(correoElectronico);
            usuario.setContrasenia(this.encriptionService.encriptPass(nuveaContrasenia));
            this.usuarioSevice.actualizarUsuario(correoElectronico,usuario);
            return true;
        }catch (Exception exception){
            return false;
        }

    }
}
