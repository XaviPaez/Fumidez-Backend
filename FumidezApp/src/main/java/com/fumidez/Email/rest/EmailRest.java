package com.fumidez.Email.rest;

import com.fumidez.Email.client.UsuarioRestClient;
import com.fumidez.Email.service.PasswordResetService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

@RestController
@RequestMapping("/email")
@Transactional
@ApplicationScope
public class EmailRest {

    @Autowired
    private UsuarioRestClient usuarioRestClient;

    @Autowired
    private PasswordResetService passwordResetService;


    @PostMapping("/recuperarPassword")
    public ResponseEntity<Boolean> recuperarContrasenia(@RequestParam String correo) {
        try {
            passwordResetService.sendPasswordResetLink(correo);
            return ResponseEntity.ok(true);
        } catch (RuntimeException e) {
            System.out.println("Algo");
            return ResponseEntity.status(400).body(false);
        }
    }
}