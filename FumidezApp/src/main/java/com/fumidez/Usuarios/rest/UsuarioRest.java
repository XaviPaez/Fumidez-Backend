package com.fumidez.Usuarios.rest;

import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.Usuarios.client.OrdenRestClient;
import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.dto.Login;
import com.fumidez.Usuarios.dto.LoginResponse;
import com.fumidez.Usuarios.dto.OrdenDto;
import com.fumidez.Usuarios.dto.UsuarioDto;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import com.fumidez.Usuarios.service.IEncriptionService;
import com.fumidez.Usuarios.service.loginService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@RestController
@RequestMapping("/usuario")
@Transactional
@ApplicationScope
public class UsuarioRest {


    // =========================================================
    // ROLES PERMITIDOS
    // =========================================================

    private static final Set<String> TIPOS_USUARIO_PERMITIDOS =
            Set.of(
                    "ADMIN",
                    "TECNICO",
                    "CLIENTE"
            );


    @Autowired
    private UsuarioRepository usuarioRepository;


    @Autowired
    private OrdenRestClient ordenRestClient;


    @Autowired
    private loginService loginService;


    @Autowired
    private IEncriptionService encriptionService;


    @Autowired
    private ClienteRepository clienteRepository;



    // =========================================================
    // LISTAR USUARIOS
    // =========================================================

    @GetMapping
    public List<UsuarioDto> findAll() {

        return usuarioRepository
                .findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }



    // =========================================================
    // LISTAR USUARIOS CON ÓRDENES
    // =========================================================

    @GetMapping("/usuarios")
    public List<UsuarioDto> findAllDtos() {

        System.out.println(
                "Buscar todos los usuarios"
        );


        List<Usuario> usuarios =
                usuarioRepository.findAll();


        return usuarios.stream()
                .map(usuario -> {

                    List<OrdenDto> ordenDtos =
                            ordenRestClient
                                    .findByIdUsuario(
                                            usuario.getId()
                                    );


                    UsuarioDto usuarioDto =
                            new UsuarioDto();


                    usuarioDto.setId(
                            usuario.getId()
                    );

                    usuarioDto.setTipo(
                            usuario.getTipo()
                    );

                    usuarioDto.setNombre(
                            usuario.getNombre()
                    );

                    usuarioDto.setCorreo(
                            usuario.getCorreo()
                    );

                    usuarioDto.setNCuenta(
                            usuario.getNCuenta()
                    );

                    usuarioDto.setRuc(
                            usuario.getRuc()
                    );

                    usuarioDto.setDireccion(
                            usuario.getDireccion()
                    );

                    usuarioDto.setTelefono(
                            usuario.getTelefono()
                    );


                    // NUEVO
                    usuarioDto.setClienteId(
                            usuario.getClienteId()
                    );


                    usuarioDto.setOrdenes(
                            ordenDtos
                    );


                    return usuarioDto;
                })
                .toList();
    }



    // =========================================================
    // BUSCAR USUARIO POR ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDto> findById(
            @PathVariable Integer id) {

        return usuarioRepository
                .findById(id)
                .map(usuario ->
                        ResponseEntity.ok(
                                toDto(usuario)
                        )
                )
                .orElseGet(() ->
                        ResponseEntity
                                .status(
                                        HttpStatus.NOT_FOUND
                                )
                                .build()
                );
    }



    // =========================================================
    // VERIFICAR CORREO
    // =========================================================

    @GetMapping("/verificarCorreo/{correo}")
    public Boolean verificarCorreo(
            @PathVariable String correo) {

        try {

            Usuario usuario =
                    usuarioRepository
                            .findByCorreo(
                                    correo
                            );


            return usuario != null;

        } catch (Exception e) {

            return false;
        }
    }



    // =========================================================
    // CREAR TOKEN RECUPERACIÓN
    // =========================================================

    @PutMapping("/actualizarToken/{token}/{correo}")
    public Boolean crearToken(
            @PathVariable String token,
            @PathVariable String correo) {

        try {

            Usuario usuario =
                    usuarioRepository
                            .findByCorreo(
                                    correo
                            );


            if (usuario == null) {

                return false;
            }


            usuario.setResetToken(
                    token
            );


            usuarioRepository.save(
                    usuario
            );


            return true;

        } catch (Exception e) {

            return false;
        }
    }



    // =========================================================
    // REESTABLECER CONTRASEÑA
    // =========================================================

    @PutMapping("/reestablecerContrasenia/{contrasenia}/{correo}/{token}")
    public Boolean reestablecerContrasenia(
            @RequestParam String contrasenia,
            @RequestParam String correo,
            @RequestParam String token) {

        try {

            Usuario usuario =
                    usuarioRepository
                            .findByCorreo(
                                    correo
                            );


            if (usuario == null) {

                return false;
            }


            if (
                    token != null
                            &&
                            token.equals(
                                    usuario.getResetToken()
                            )
            ) {

                loginService
                        .cambiarContrasenia(
                                correo,
                                contrasenia
                        );


                return true;
            }


            return false;

        } catch (Exception e) {

            return false;
        }
    }



    // =========================================================
    // LOGIN
    // =========================================================

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody Login login) {

        return loginService
                .loginUsuario(
                        login
                );
    }



    // =========================================================
    // USUARIO CON ÓRDENES
    // =========================================================

    @GetMapping("/orden/{id}")
    public ResponseEntity<UsuarioDto> findByIdOrdenes(
            @PathVariable Integer id) {


        Optional<Usuario> usuarioOptional =
                usuarioRepository.findById(id);


        if (
                usuarioOptional.isEmpty()
        ) {

            return ResponseEntity
                    .status(
                            HttpStatus.NOT_FOUND
                    )
                    .build();
        }


        Usuario usuario =
                usuarioOptional.get();


        List<OrdenDto> ordenes =
                ordenRestClient
                        .findByIdUsuario(
                                id
                        );


        UsuarioDto usuarioDto =
                new UsuarioDto();


        usuarioDto.setId(
                usuario.getId()
        );

        usuarioDto.setTipo(
                usuario.getTipo()
        );

        usuarioDto.setNombre(
                usuario.getNombre()
        );

        usuarioDto.setCorreo(
                usuario.getCorreo()
        );

        usuarioDto.setNCuenta(
                usuario.getNCuenta()
        );

        usuarioDto.setDireccion(
                usuario.getDireccion()
        );

        usuarioDto.setRuc(
                usuario.getRuc()
        );

        usuarioDto.setTelefono(
                usuario.getTelefono()
        );


        // NUEVO
        usuarioDto.setClienteId(
                usuario.getClienteId()
        );


        usuarioDto.setOrdenes(
                ordenes
        );


        return ResponseEntity.ok(
                usuarioDto
        );
    }



    // =========================================================
    // CREAR USUARIO
    // =========================================================

    @PostMapping
    public ResponseEntity<String> create(
            @RequestBody Usuario usuario) {


        try {

            // =============================================
            // NORMALIZAR Y VALIDAR ROL
            // =============================================

            String tipo =
                    normalizarTipo(
                            usuario.getTipo()
                    );


            if (
                    !TIPOS_USUARIO_PERMITIDOS
                            .contains(tipo)
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "Tipo de usuario inválido. "
                                        +
                                        "Valores permitidos: "
                                        +
                                        "ADMIN, TECNICO, CLIENTE"
                        );
            }


            usuario.setTipo(
                    tipo
            );


            // =============================================
            // VALIDAR CLIENTE
            // =============================================

            if (
                    "CLIENTE".equals(tipo)
            ) {

                if (
                        usuario.getClienteId()
                                == null
                ) {

                    return ResponseEntity
                            .badRequest()
                            .body(
                                    "Un usuario CLIENTE debe estar asociado a un cliente."
                            );
                }


                if (
                        !clienteRepository
                                .existsById(
                                        usuario.getClienteId()
                                )
                ) {

                    return ResponseEntity
                            .badRequest()
                            .body(
                                    "El cliente seleccionado no existe."
                            );
                }

            } else {

                // ADMIN y TECNICO no se asocian
                // a una empresa cliente.

                usuario.setClienteId(
                        null
                );
            }


            // =============================================
            // CREAR USUARIO
            // =============================================

            loginService
                    .registerUser(
                            usuario
                    );


            return ResponseEntity
                    .status(
                            HttpStatus.CREATED
                    )
                    .body(
                            "Usuario creado correctamente"
                    );


        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                                    != null
                                    ? e.getMessage()
                                    : "No se pudo crear el usuario"
                    );
        }
    }



    // =========================================================
    // ELIMINAR USUARIO
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id) {


        if (
                !usuarioRepository
                        .existsById(id)
        ) {

            return ResponseEntity
                    .status(
                            HttpStatus.NOT_FOUND
                    )
                    .build();
        }


        usuarioRepository
                .deleteById(
                        id
                );


        return ResponseEntity
                .ok()
                .build();
    }



    // =========================================================
    // ACTUALIZAR USUARIO
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<String> update(
            @PathVariable Integer id,
            @RequestBody Usuario usuarioActualizado) {

        System.out.println(
                "Actualizar usuario con ID: " + id
        );

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findById(id);

        if (usuarioOptional.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Usuario no encontrado.");
        }

        Usuario usuarioExistente =
                usuarioOptional.get();


        // =========================================
        // VALIDAR TIPO DE USUARIO
        // =========================================

        String tipo =
                normalizarTipo(
                        usuarioActualizado.getTipo()
                );

        if (!TIPOS_USUARIO_PERMITIDOS.contains(tipo)) {
            return ResponseEntity
                    .badRequest()
                    .body(
                            "Tipo de usuario inválido. " +
                                    "Valores permitidos: ADMIN, TECNICO, CLIENTE"
                    );
        }


        // =========================================
        // VALIDAR CLIENTE ASOCIADO
        // =========================================

        if ("CLIENTE".equals(tipo)) {

            if (usuarioActualizado.getClienteId() == null) {
                return ResponseEntity
                        .badRequest()
                        .body(
                                "Un usuario CLIENTE debe estar asociado a un cliente."
                        );
            }

            if (!clienteRepository.existsById(
                    usuarioActualizado.getClienteId()
            )) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "El cliente seleccionado no existe."
                        );
            }

            usuarioExistente.setClienteId(
                    usuarioActualizado.getClienteId()
            );

        } else {

            // ADMIN y TECNICO no pertenecen
            // a un cliente específico.
            usuarioExistente.setClienteId(null);
        }


        // =========================================
        // ACTUALIZAR DATOS
        // =========================================

        usuarioExistente.setNombre(
                usuarioActualizado.getNombre()
        );

        usuarioExistente.setTipo(tipo);

        usuarioExistente.setCorreo(
                usuarioActualizado.getCorreo()
        );

        usuarioExistente.setNCuenta(
                usuarioActualizado.getNCuenta()
        );

        usuarioExistente.setRuc(
                usuarioActualizado.getRuc()
        );

        usuarioExistente.setDireccion(
                usuarioActualizado.getDireccion()
        );

        usuarioExistente.setTelefono(
                usuarioActualizado.getTelefono()
        );


        // =========================================
        // ACTUALIZAR CONTRASEÑA SOLO SI SE ENVÍA
        // =========================================

        if (
                usuarioActualizado.getContrasenia() != null
                        &&
                        !usuarioActualizado.getContrasenia().isBlank()
        ) {

            usuarioExistente.setContrasenia(
                    encriptionService.encriptPass(
                            usuarioActualizado.getContrasenia()
                    )
            );
        }


        // =========================================
        // GUARDAR
        // =========================================

        usuarioRepository.save(
                usuarioExistente
        );


        return ResponseEntity
                .ok(
                        "Usuario actualizado correctamente"
                );
    }
    // =========================================================
    // RECUPERAR CONTRASEÑA
    // =========================================================

    @PutMapping("/recuperarPass")
    public ResponseEntity<Boolean> recuperarContrasenia(
            @RequestParam String correo,
            @RequestParam String password,
            @RequestParam String token) {


        try {

            Usuario usuario =
                    usuarioRepository
                            .findByCorreo(
                                    correo
                            );


            if (usuario == null) {

                return ResponseEntity
                        .status(
                                HttpStatus.BAD_REQUEST
                        )
                        .body(false);
            }


            if (
                    usuario.getResetToken()
                            != null
                            &&
                            usuario.getResetToken()
                                    .equals(token)
            ) {

                loginService
                        .cambiarContrasenia(
                                correo,
                                password
                        );


                return ResponseEntity
                        .ok(true);
            }


            return ResponseEntity
                    .status(
                            HttpStatus.BAD_REQUEST
                    )
                    .body(false);


        } catch (Exception e) {

            return ResponseEntity
                    .status(
                            HttpStatus.BAD_REQUEST
                    )
                    .body(false);
        }
    }



    // =========================================================
    // CONVERTIR A DTO
    // =========================================================

    private UsuarioDto toDto(
            Usuario usuario) {


        return UsuarioDto.builder()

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

                .nCuenta(
                        usuario.getNCuenta()
                )

                .ruc(
                        usuario.getRuc()
                )

                .direccion(
                        usuario.getDireccion()
                )

                .telefono(
                        usuario.getTelefono()
                )

                .clienteId(
                        usuario.getClienteId()
                )

                .build();
    }



    // =========================================================
    // NORMALIZAR TIPO
    // =========================================================

    private String normalizarTipo(
            String tipo) {


        if (tipo == null) {

            return "";
        }


        return tipo
                .trim()
                .toUpperCase();
    }
}