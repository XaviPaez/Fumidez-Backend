package com.fumidez.OrdenTrabajo.rest;

import com.fumidez.OrdenTrabajo.db.AgendaTrabajo;
import com.fumidez.OrdenTrabajo.enums.EstadoAgenda;
import com.fumidez.OrdenTrabajo.repository.AgendaTrabajoRepository;
import com.fumidez.Fumidez.repository.ClienteRepository;
import com.fumidez.Fumidez.repository.SucursalClienteRepository;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/agenda")
@RequiredArgsConstructor
public class AgendaTrabajoRest {

    private final AgendaTrabajoRepository agendaRepository;
    private final ClienteRepository clienteRepository;
    private final SucursalClienteRepository sucursalRepository;
    private final UsuarioRepository usuarioRepository;


    // =========================================================
    // LISTAR TODA LA AGENDA
    // =========================================================

    @GetMapping
    public List<AgendaTrabajo> findAll() {

        return agendaRepository.findAll();
    }


    // =========================================================
    // BUSCAR POR ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<AgendaTrabajo> findById(
            @PathVariable Integer id
    ) {

        return agendaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }


    // =========================================================
    // BUSCAR POR FECHA
    // =========================================================

    @GetMapping("/fecha/{fecha}")
    public List<AgendaTrabajo> findByFecha(
            @PathVariable LocalDate fecha
    ) {

        return agendaRepository.findByFecha(fecha);
    }


    // =========================================================
    // BUSCAR ENTRE FECHAS
    // =========================================================

    @GetMapping("/rango")
    public List<AgendaTrabajo> findByRango(
            @RequestParam LocalDate desde,
            @RequestParam LocalDate hasta
    ) {

        return agendaRepository.findByFechaBetween(
                desde,
                hasta
        );
    }


    // =========================================================
    // CREAR RESERVA / TRABAJO AGENDADO
    // =========================================================

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody AgendaTrabajo agenda
    ) {

        // -----------------------------------------------------
        // FECHA
        // -----------------------------------------------------

        if (agenda.getFecha() == null) {

            return ResponseEntity
                    .badRequest()
                    .body("La fecha es obligatoria");
        }


        // -----------------------------------------------------
        // HORARIO
        // -----------------------------------------------------

        if (
                agenda.getHoraInicio() == null
                        ||
                        agenda.getHoraFin() == null
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "La hora de inicio y la hora de fin son obligatorias"
                    );
        }


        if (
                !agenda.getHoraFin()
                        .isAfter(
                                agenda.getHoraInicio()
                        )
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "La hora de fin debe ser posterior a la hora de inicio"
                    );
        }


        // -----------------------------------------------------
        // TÍTULO
        // -----------------------------------------------------

        if (
                agenda.getTitulo() == null
                        ||
                        agenda.getTitulo().isBlank()
        ) {

            return ResponseEntity
                    .badRequest()
                    .body("El título es obligatorio");
        }


        // -----------------------------------------------------
        // CLIENTE
        // -----------------------------------------------------

        if (
                agenda.getClienteId() != null
                        &&
                        !clienteRepository.existsById(
                                agenda.getClienteId()
                        )
        ) {

            return ResponseEntity
                    .badRequest()
                    .body("El cliente seleccionado no existe");
        }


        // -----------------------------------------------------
        // SUCURSAL
        // -----------------------------------------------------

        if (agenda.getSucursalId() != null) {

            var sucursal =
                    sucursalRepository.findById(
                            agenda.getSucursalId()
                    );

            if (sucursal.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "La sucursal seleccionada no existe"
                        );
            }


            /*
             * Si se seleccionó cliente y sucursal,
             * comprobamos que realmente pertenezcan.
             */
            if (
                    agenda.getClienteId() != null
                            &&
                            !sucursal.get()
                                    .getClienteId()
                                    .equals(
                                            agenda.getClienteId()
                                    )
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "La sucursal no pertenece al cliente seleccionado"
                        );
            }
        }


        // -----------------------------------------------------
        // TÉCNICO
        // -----------------------------------------------------

        if (
                agenda.getUsuarioId() != null
                        &&
                        !usuarioRepository.existsById(
                                agenda.getUsuarioId()
                        )
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "El técnico seleccionado no existe"
                    );
        }


        // -----------------------------------------------------
        // DATOS CONTROLADOS POR BACKEND
        // -----------------------------------------------------

        agenda.setId(null);

        agenda.setOrdenTrabajoId(null);


        if (agenda.getEstado() == null) {

            agenda.setEstado(
                    EstadoAgenda.AGENDADO
            );
        }


        AgendaTrabajo guardada =
                agendaRepository.save(agenda);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardada);
    }


    // =========================================================
    // ACTUALIZAR RESERVA
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody AgendaTrabajo datos
    ) {

        return agendaRepository.findById(id)
                .map(agenda -> {

                    /*
                     * Una agenda que ya generó una orden
                     * no debería cambiar cliente/fecha/horario
                     * desde este endpoint.
                     */
                    if (
                            agenda.getOrdenTrabajoId() != null
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "Esta reserva ya tiene una orden de trabajo asociada"
                                );
                    }


                    if (datos.getFecha() == null) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "La fecha es obligatoria"
                                );
                    }


                    if (
                            datos.getHoraInicio() == null
                                    ||
                                    datos.getHoraFin() == null
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "El horario es obligatorio"
                                );
                    }


                    if (
                            !datos.getHoraFin()
                                    .isAfter(
                                            datos.getHoraInicio()
                                    )
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "La hora de fin debe ser posterior a la hora de inicio"
                                );
                    }


                    if (
                            datos.getTitulo() == null
                                    ||
                                    datos.getTitulo().isBlank()
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "El título es obligatorio"
                                );
                    }


                    // CLIENTE

                    if (
                            datos.getClienteId() != null
                                    &&
                                    !clienteRepository.existsById(
                                            datos.getClienteId()
                                    )
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "El cliente seleccionado no existe"
                                );
                    }


                    // SUCURSAL

                    if (datos.getSucursalId() != null) {

                        var sucursal =
                                sucursalRepository.findById(
                                        datos.getSucursalId()
                                );

                        if (sucursal.isEmpty()) {

                            return ResponseEntity
                                    .badRequest()
                                    .body(
                                            "La sucursal seleccionada no existe"
                                    );
                        }


                        if (
                                datos.getClienteId() != null
                                        &&
                                        !sucursal.get()
                                                .getClienteId()
                                                .equals(
                                                        datos.getClienteId()
                                                )
                        ) {

                            return ResponseEntity
                                    .badRequest()
                                    .body(
                                            "La sucursal no pertenece al cliente seleccionado"
                                    );
                        }
                    }


                    // TÉCNICO

                    if (
                            datos.getUsuarioId() != null
                                    &&
                                    !usuarioRepository.existsById(
                                            datos.getUsuarioId()
                                    )
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "El técnico seleccionado no existe"
                                );
                    }


                    // ACTUALIZAR

                    agenda.setFecha(
                            datos.getFecha()
                    );

                    agenda.setHoraInicio(
                            datos.getHoraInicio()
                    );

                    agenda.setHoraFin(
                            datos.getHoraFin()
                    );

                    agenda.setClienteId(
                            datos.getClienteId()
                    );

                    agenda.setSucursalId(
                            datos.getSucursalId()
                    );

                    agenda.setUsuarioId(
                            datos.getUsuarioId()
                    );

                    agenda.setTitulo(
                            datos.getTitulo()
                    );

                    agenda.setDescripcion(
                            datos.getDescripcion()
                    );


                    if (datos.getEstado() != null) {

                        agenda.setEstado(
                                datos.getEstado()
                        );
                    }


                    return ResponseEntity.ok(
                            agendaRepository.save(agenda)
                    );
                })

                .orElseGet(
                        () ->
                                ResponseEntity
                                        .notFound()
                                        .build()
                );
    }



    // =========================================================
    // VINCULAR RESERVA CON ORDEN DE TRABAJO
    // =========================================================

    @PatchMapping("/{agendaId}/orden/{ordenId}")
    public ResponseEntity<?> vincularOrden(
            @PathVariable Integer agendaId,
            @PathVariable Integer ordenId
    ) {

        return agendaRepository.findById(agendaId)
                .map(agenda -> {

                    if (agenda.getOrdenTrabajoId() != null) {
                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "Esta reserva ya tiene una orden de trabajo asociada"
                                );
                    }

                    if (agenda.getEstado() == EstadoAgenda.CANCELADO) {
                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "No se puede asociar una orden a una reserva cancelada"
                                );
                    }

                    agenda.setOrdenTrabajoId(ordenId);
                    agenda.setEstado(EstadoAgenda.ORDEN_CREADA);

                    return ResponseEntity.ok(
                            agendaRepository.save(agenda)
                    );
                })
                .orElseGet(
                        () -> ResponseEntity
                                .notFound()
                                .build()
                );
    }


    // =========================================================
    // CANCELAR
    // =========================================================

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(
            @PathVariable Integer id
    ) {

        return agendaRepository.findById(id)
                .map(agenda -> {

                    if (
                            agenda.getOrdenTrabajoId() != null
                    ) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        "La reserva ya tiene una orden de trabajo asociada"
                                );
                    }


                    agenda.setEstado(
                            EstadoAgenda.CANCELADO
                    );


                    return ResponseEntity.ok(
                            agendaRepository.save(agenda)
                    );
                })

                .orElseGet(
                        () ->
                                ResponseEntity
                                        .notFound()
                                        .build()
                );
    }
}