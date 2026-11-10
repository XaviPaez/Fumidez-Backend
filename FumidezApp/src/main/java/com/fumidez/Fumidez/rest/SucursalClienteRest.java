package com.fumidez.Fumidez.rest;

import com.fumidez.Fumidez.db.SucursalCliente;
import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.Fumidez.repository.SucursalClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sucursales")
@RequiredArgsConstructor
public class SucursalClienteRest {

    private final SucursalClienteRepository sucursalRepository;
    private final ClienteRepository clienteRepository;

    // =========================================================
    // LISTAR TODAS
    // =========================================================

    @GetMapping
    public List<SucursalCliente> findAll() {
        return sucursalRepository.findAll();
    }

    // =========================================================
    // BUSCAR POR ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<SucursalCliente> findById(
            @PathVariable Integer id
    ) {

        return sucursalRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }

    // =========================================================
    // SUCURSALES DE UN CLIENTE
    // =========================================================

    @GetMapping("/cliente/{clienteId}")
    public List<SucursalCliente> findByCliente(
            @PathVariable Integer clienteId
    ) {

        return sucursalRepository
                .findByClienteId(clienteId);
    }

    // =========================================================
    // SUCURSALES ACTIVAS DE UN CLIENTE
    // Usaremos esta ruta al crear una orden.
    // =========================================================

    @GetMapping("/cliente/{clienteId}/activas")
    public List<SucursalCliente> findActivasByCliente(
            @PathVariable Integer clienteId
    ) {

        return sucursalRepository
                .findByClienteIdAndActivaTrue(clienteId);
    }

    // =========================================================
    // CREAR
    // =========================================================

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody SucursalCliente sucursal
    ) {

        if (sucursal.getClienteId() == null) {
            return ResponseEntity
                    .badRequest()
                    .body("El cliente es obligatorio");
        }

        if (!clienteRepository.existsById(
                sucursal.getClienteId()
        )) {
            return ResponseEntity
                    .badRequest()
                    .body("El cliente no existe");
        }

        if (
                sucursal.getNombre() == null
                        ||
                        sucursal.getNombre().isBlank()
        ) {
            return ResponseEntity
                    .badRequest()
                    .body("El nombre de la sucursal es obligatorio");
        }

        sucursal.setId(null);

        if (sucursal.getActiva() == null) {
            sucursal.setActiva(true);
        }

        SucursalCliente guardada =
                sucursalRepository.save(sucursal);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardada);
    }

    // =========================================================
    // ACTUALIZAR
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody SucursalCliente datos
    ) {

        return sucursalRepository.findById(id)
                .map(sucursal -> {

                    if (
                            datos.getNombre() == null
                                    ||
                                    datos.getNombre().isBlank()
                    ) {
                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "El nombre de la sucursal es obligatorio"
                                );
                    }

                    /*
                     * No cambiamos clienteId aquí.
                     * Una sucursal creada para un cliente
                     * continúa perteneciendo a ese cliente.
                     */

                    sucursal.setNombre(
                            datos.getNombre()
                    );

                    sucursal.setDireccion(
                            datos.getDireccion()
                    );

                    sucursal.setPersonaContacto(
                            datos.getPersonaContacto()
                    );

                    sucursal.setCorreoContacto(
                            datos.getCorreoContacto()
                    );

                    sucursal.setTelefonoContacto(
                            datos.getTelefonoContacto()
                    );

                    if (datos.getActiva() != null) {
                        sucursal.setActiva(
                                datos.getActiva()
                        );
                    }

                    return ResponseEntity.ok(
                            sucursalRepository.save(sucursal)
                    );
                })
                .orElseGet(
                        () -> ResponseEntity
                                .notFound()
                                .build()
                );
    }
}