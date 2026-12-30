package com.fumidez.OrdenTrabajo.rest;

import com.fumidez.OrdenTrabajo.Service.EmailService;
import com.fumidez.OrdenTrabajo.client.ClienteRestClient;
import com.fumidez.OrdenTrabajo.client.UsuarioRestClient;
import com.fumidez.OrdenTrabajo.db.OrdenTrabajo;
import com.fumidez.OrdenTrabajo.db.Servicio;
import com.fumidez.OrdenTrabajo.dto.ClienteDto;
import com.fumidez.OrdenTrabajo.dto.OrdenDto;
import com.fumidez.OrdenTrabajo.dto.ServicioDto;
import com.fumidez.OrdenTrabajo.dto.UsuarioDto;
import com.fumidez.OrdenTrabajo.enums.EstadoOrdenTrabajo;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.fumidez.Fumidez.db.SucursalCliente;
import com.fumidez.Fumidez.repository.SucursalClienteRepository;

@RestController
@RequestMapping("/orden")
@Transactional
@ApplicationScope
public class OrdenRest {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private UsuarioRestClient usuarioRestClient;

    @Autowired
    private ClienteRestClient clienteRestClient;
    @Autowired
    private SucursalClienteRepository sucursalClienteRepository;
    @Autowired
    private EmailService emailService;


    // =========================================================
    // LISTAR ÓRDENES SIMPLES
    // =========================================================

    @GetMapping
    public List<OrdenTrabajo> findAllOrderes() {

        return ordenRepository.findAll();
    }


    // =========================================================
    // LISTAR ÓRDENES CON CLIENTE, USUARIO Y SERVICIOS
    // =========================================================

    @GetMapping("/ordenes")
    public List<OrdenDto> findAllDtos() {

        List<OrdenTrabajo> ordenes =
                ordenRepository.findAll();


        return ordenes.stream()

                .map(ordenTrabajo -> {

                    UsuarioDto usuarioDto =
                            null;

                    ClienteDto clienteDto =
                            null;


                    if (
                            ordenTrabajo.getIdUsuarios()
                                    != null
                    ) {

                        usuarioDto =
                                usuarioRestClient.findById(
                                        ordenTrabajo.getIdUsuarios()
                                );
                    }


                    if (
                            ordenTrabajo.getIdClientes()
                                    != null
                    ) {

                        clienteDto =
                                clienteRestClient.findById(
                                        ordenTrabajo.getIdClientes()
                                );
                    }


                    OrdenDto ordenDto =
                            new OrdenDto();


                    ordenDto.setId(
                            ordenTrabajo.getId()
                    );

                    ordenDto.setUsuario(
                            usuarioDto
                    );

                    ordenDto.setCliente(
                            clienteDto
                    );
                    ordenDto.setIdSucursal(
                            ordenTrabajo.getIdSucursal()
                    );

                    // El DTO sigue enviando el estado como String
                    // para mantener compatible el frontend.
                    ordenDto.setEstado(
                            ordenTrabajo.getEstado() != null
                                    ? ordenTrabajo.getEstado().name()
                                    : null
                    );


                    ordenDto.setFecha(
                            ordenTrabajo.getFecha()
                    );

                    ordenDto.setHora(
                            ordenTrabajo.getHora()
                    );

                    ordenDto.setHoraFin(
                            ordenTrabajo.getHoraFin()
                    );

                    ordenDto.setNumeroOrden(
                            ordenTrabajo.getNumeroOrden()
                    );

                    ordenDto.setDescripcion(
                            ordenTrabajo.getDescripcion()
                    );

                    ordenDto.setArea(
                            ordenTrabajo.getArea()
                    );

                    ordenDto.setFechaFirma(
                            ordenTrabajo.getFechaFirma()
                    );

                    if (ordenTrabajo.getFirmaCliente() != null) {
                        ordenDto.setFirmaCliente(
                                "data:image/png;base64," +
                                        java.util.Base64.getEncoder()
                                                .encodeToString(
                                                        ordenTrabajo.getFirmaCliente()
                                                )
                        );
                    }
                    ordenDto.setFechaFirmaAdmin(
                            ordenTrabajo.getFechaFirmaAdmin()
                    );
                    if (ordenTrabajo.getFirmaAdmin() != null) {
                        ordenDto.setFirmaAdmin(
                                "data:image/png;base64," +
                                        java.util.Base64.getEncoder()
                                                .encodeToString(
                                                        ordenTrabajo.getFirmaAdmin()
                                                )
                        );
                    }
                    // Servicios de la orden
                    List<ServicioDto> serviciosDto =
                            ordenTrabajo.getServicios()
                                    .stream()

                                    .map(servicio -> {

                                        ServicioDto servicioDto =
                                                new ServicioDto();

                                        servicioDto.setId(
                                                servicio.getId()
                                        );

                                        servicioDto.setTipoServicio(
                                                servicio.getTipoServicio()
                                        );

                                        return servicioDto;
                                    })

                                    .collect(
                                            Collectors.toList()
                                    );


                    ordenDto.setServicios(
                            serviciosDto
                    );


                    return ordenDto;
                })

                .collect(
                        Collectors.toList()
                );
    }


    // =========================================================
    // OBTENER ORDEN POR ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<OrdenDto> findById(
            @PathVariable Integer id) {

        System.out.println(
                "Buscar orden por id: " + id
        );


        Optional<OrdenTrabajo> ordenTrabajoOpt =
                ordenRepository.findById(id);


        if (
                ordenTrabajoOpt.isEmpty()
        ) {

            return ResponseEntity
                    .status(
                            HttpStatus.NOT_FOUND
                    )
                    .build();
        }


        OrdenTrabajo ordenTrabajo =
                ordenTrabajoOpt.get();


        UsuarioDto usuarioDto =
                null;

        ClienteDto clienteDto =
                null;


        if (
                ordenTrabajo.getIdUsuarios()
                        != null
        ) {

            usuarioDto =
                    usuarioRestClient.findById(
                            ordenTrabajo.getIdUsuarios()
                    );
        }


        if (
                ordenTrabajo.getIdClientes()
                        != null
        ) {

            clienteDto =
                    clienteRestClient.findById(
                            ordenTrabajo.getIdClientes()
                    );
        }


        OrdenDto ordenDto =
                new OrdenDto();


        ordenDto.setId(
                ordenTrabajo.getId()
        );

        ordenDto.setUsuario(
                usuarioDto
        );

        ordenDto.setCliente(
                clienteDto
        );

        ordenDto.setIdSucursal(
                ordenTrabajo.getIdSucursal()
        );

        ordenDto.setEstado(
                ordenTrabajo.getEstado() != null
                        ? ordenTrabajo.getEstado().name()
                        : null
        );


        ordenDto.setFecha(
                ordenTrabajo.getFecha()
        );

        ordenDto.setHora(
                ordenTrabajo.getHora()
        );

        ordenDto.setHoraFin(
                ordenTrabajo.getHoraFin()
        );

        ordenDto.setNumeroOrden(
                ordenTrabajo.getNumeroOrden()
        );

        ordenDto.setDescripcion(
                ordenTrabajo.getDescripcion()
        );

        ordenDto.setArea(
                ordenTrabajo.getArea()
        );

        ordenDto.setFechaFirma(
                ordenTrabajo.getFechaFirma()
        );

        if (ordenTrabajo.getFirmaCliente() != null) {
            ordenDto.setFirmaCliente(
                    "data:image/png;base64," +
                            java.util.Base64.getEncoder()
                                    .encodeToString(
                                            ordenTrabajo.getFirmaCliente()
                                    )
            );
        }
        ordenDto.setFechaFirmaAdmin(
                ordenTrabajo.getFechaFirmaAdmin()
        );
        if (ordenTrabajo.getFirmaAdmin() != null) {
            ordenDto.setFirmaAdmin(
                    "data:image/png;base64," +
                            java.util.Base64.getEncoder()
                                    .encodeToString(
                                            ordenTrabajo.getFirmaAdmin()
                                    )
            );
        }
        List<ServicioDto> serviciosDto =
                ordenTrabajo.getServicios()
                        .stream()

                        .map(servicio -> {

                            ServicioDto servicioDto =
                                    new ServicioDto();

                            servicioDto.setId(
                                    servicio.getId()
                            );

                            servicioDto.setTipoServicio(
                                    servicio.getTipoServicio()
                            );

                            return servicioDto;
                        })

                        .collect(
                                Collectors.toList()
                        );


        ordenDto.setServicios(
                serviciosDto
        );


        return ResponseEntity.ok(
                ordenDto
        );
    }


    // =========================================================
    // CREAR ORDEN
    // =========================================================

    // =========================================================
// CREAR ORDEN
// =========================================================

    @PostMapping
    public ResponseEntity<Object> create(
            @RequestBody OrdenTrabajo ordenTrabajo
    ) {

        System.out.println(
                "Crear nueva orden de trabajo con servicios"
        );

        // =====================================================
        // 1. ESTADO INICIAL
        // =====================================================

        ordenTrabajo.setEstado(
                EstadoOrdenTrabajo.PENDIENTE
        );


        // =====================================================
        // 2. VALIDACIONES BÁSICAS
        // =====================================================

        if (ordenTrabajo.getIdUsuarios() == null) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "El técnico es obligatorio"
                    );
        }


        if (ordenTrabajo.getIdClientes() == null) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "El cliente es obligatorio"
                    );
        }


        // =====================================================
        // 3. VALIDAR SUCURSAL
        // =====================================================

        SucursalCliente sucursalSeleccionada = null;

        if (ordenTrabajo.getIdSucursal() != null) {

            Optional<SucursalCliente> sucursalOptional =
                    sucursalClienteRepository.findById(
                            ordenTrabajo.getIdSucursal()
                    );


            if (sucursalOptional.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "La sucursal seleccionada no existe"
                        );
            }


            sucursalSeleccionada =
                    sucursalOptional.get();


            if (
                    !sucursalSeleccionada
                            .getClienteId()
                            .equals(
                                    ordenTrabajo.getIdClientes()
                            )
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "La sucursal seleccionada "
                                        + "no pertenece al cliente"
                        );
            }


            if (
                    Boolean.FALSE.equals(
                            sucursalSeleccionada.getActiva()
                    )
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "La sucursal seleccionada "
                                        + "se encuentra inactiva"
                        );
            }
        }


        // =====================================================
        // 4. ASOCIAR SERVICIOS CON LA ORDEN
        // =====================================================

        if (ordenTrabajo.getServicios() != null) {

            for (
                    Servicio servicio :
                    ordenTrabajo.getServicios()
            ) {

                servicio.setOrdenTrabajo(
                        ordenTrabajo
                );
            }
        }


        // =====================================================
        // 4.5 ASIGNAR NÚMERO DE ORDEN AUTOMÁTICO
        // =====================================================
        // Numeración continua gestionada por el sistema: se
        // toma el máximo numérico existente y se suma 1. Lo que
        // venga en el body se ignora; la secuencia arranca en 1
        // cuando la base está vacía.

        Integer maxNumeroOrden =
                ordenRepository.findMaxNumeroOrdenNumerico();

        int siguienteNumero =
                (maxNumeroOrden == null ? 0 : maxNumeroOrden) + 1;

        ordenTrabajo.setNumeroOrden(
                String.valueOf(siguienteNumero)
        );


        // =====================================================
        // 5. GUARDAR ORDEN
        // =====================================================

        OrdenTrabajo ordenGuardada =
                ordenRepository.save(
                        ordenTrabajo
                );


        System.out.println(
                "ORDEN GUARDADA ID: "
                        + ordenGuardada.getId()
        );

        System.out.println(
                "CLIENTE ID: "
                        + ordenGuardada.getIdClientes()
        );

        System.out.println(
                "TECNICO ID: "
                        + ordenGuardada.getIdUsuarios()
        );

        System.out.println(
                "SUCURSAL ID: "
                        + ordenGuardada.getIdSucursal()
        );


        // =====================================================
        // 6. OBTENER CLIENTE Y TÉCNICO
        // =====================================================

        UsuarioDto usuarioDto =
                usuarioRestClient.findById(
                        ordenGuardada.getIdUsuarios()
                );


        ClienteDto clienteDto =
                clienteRestClient.findById(
                        ordenGuardada.getIdClientes()
                );


        if (usuarioDto == null) {

            System.err.println(
                    "No se encontró el técnico de la orden"
            );
        }


        if (clienteDto == null) {

            System.err.println(
                    "No se encontró el cliente de la orden"
            );

            var response = new Object() {

                public final Integer id =
                        ordenGuardada.getId();

                public final String mensaje =
                        "Orden creada, pero no se pudo obtener información del cliente";
            };

            return ResponseEntity
                    .status(
                            HttpStatus.CREATED
                    )
                    .body(
                            response
                    );
        }


        // =====================================================
        // 7. PREPARAR SERVICIOS PARA LOS CORREOS
        // =====================================================

        String serviciosOrden =
                ordenGuardada.getServicios() != null

                        ? ordenGuardada
                        .getServicios()
                        .stream()

                        .map(
                                Servicio::getTipoServicio
                        )

                        .filter(
                                tipo ->
                                        tipo != null
                                                &&
                                                !tipo.isBlank()
                        )

                        .distinct()

                        .collect(
                                Collectors.joining(", ")
                        )

                        : "";


        if (serviciosOrden.isBlank()) {

            serviciosOrden =
                    "Servicio de control de plagas";
        }


        // =====================================================
        // 8. CORREO AL TÉCNICO
        // =====================================================

        if (
                usuarioDto != null
                        &&
                        usuarioDto.getCorreo() != null
                        &&
                        !usuarioDto.getCorreo().isBlank()
        ) {

            System.out.println(
                    "ENVIANDO CORREO AL TÉCNICO: "
                            + usuarioDto.getCorreo()
            );


            emailService.sendAssignedWorkEmail(
                    usuarioDto.getCorreo().trim(),
                    usuarioDto.getNombre(),
                    clienteDto.getNombre(),
                    ordenGuardada.getFecha(),
                    ordenGuardada.getHora(),
                    ordenGuardada.getHoraFin()
            );

        } else {

            System.err.println(
                    "El técnico no tiene correo configurado"
            );
        }


        // =====================================================
        // 9. CORREO AL RESPONSABLE PRINCIPAL DEL CLIENTE
        // =====================================================

        String correoClientePrincipal =
                clienteDto.getCorreo();


        if (
                correoClientePrincipal != null
                        &&
                        !correoClientePrincipal.isBlank()
        ) {

            correoClientePrincipal =
                    correoClientePrincipal.trim();


            String nombreResponsable =
                    clienteDto.getPersonaEncargada();


            if (
                    nombreResponsable == null
                            ||
                            nombreResponsable.isBlank()
            ) {

                nombreResponsable =
                        clienteDto.getNombre();
            }


            System.out.println(
                    "ENVIANDO CORREO AL RESPONSABLE PRINCIPAL"
            );

            System.out.println(
                    "RESPONSABLE: "
                            + nombreResponsable
            );

            System.out.println(
                    "CORREO: "
                            + correoClientePrincipal
            );


            emailService.sendWorkConfirmationToClient(
                    correoClientePrincipal,
                    nombreResponsable,
                    serviciosOrden,
                    ordenGuardada.getFecha(),
                    ordenGuardada.getHora(),
                    ordenGuardada.getHoraFin()
            );

        } else {

            System.err.println(
                    "El cliente no tiene correo principal configurado"
            );
        }


        // =====================================================
        // 10. CORREO AL CONTACTO DE LA SUCURSAL
        // =====================================================

        if (sucursalSeleccionada != null) {

            System.out.println(
                    "SUCURSAL SELECCIONADA: "
                            + sucursalSeleccionada.getNombre()
            );

            System.out.println(
                    "PERSONA CONTACTO SUCURSAL: "
                            + sucursalSeleccionada.getPersonaContacto()
            );

            System.out.println(
                    "CORREO CONTACTO SUCURSAL: "
                            + sucursalSeleccionada.getCorreoContacto()
            );


            String correoSucursal =
                    sucursalSeleccionada.getCorreoContacto();


            if (
                    correoSucursal != null
                            &&
                            !correoSucursal.isBlank()
            ) {

                correoSucursal =
                        correoSucursal.trim();


                String nombreContacto =
                        sucursalSeleccionada
                                .getPersonaContacto();


                if (
                        nombreContacto == null
                                ||
                                nombreContacto.isBlank()
                ) {

                    nombreContacto =
                            sucursalSeleccionada.getNombre();
                }


                System.out.println(
                        "ENVIANDO CORREO A CONTACTO DE SUCURSAL"
                );

                System.out.println(
                        "DESTINATARIO: "
                                + correoSucursal
                );

                System.out.println(
                        "CONTACTO: "
                                + nombreContacto
                );


                emailService.sendWorkConfirmationToClient(
                        correoSucursal,
                        nombreContacto,
                        serviciosOrden,
                        ordenGuardada.getFecha(),
                        ordenGuardada.getHora(),
                        ordenGuardada.getHoraFin()
                );


                System.out.println(
                        "CORREO DE SUCURSAL PROCESADO"
                );

            } else {

                System.err.println(
                        "La sucursal "
                                + sucursalSeleccionada.getNombre()
                                + " no tiene correo de contacto"
                );
            }

        } else {

            System.out.println(
                    "La orden no tiene sucursal asignada"
            );
        }


        // =====================================================
        // 11. RESPUESTA
        // =====================================================

        var response = new Object() {

            public final Integer id =
                    ordenGuardada.getId();

            public final String mensaje =
                    "Orden creada con servicios";
        };

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        response
                );
    }
    // =========================================================
    // ELIMINAR ORDEN
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id) {

        System.out.println(
                "Eliminar orden: " + id
        );


        if (
                !ordenRepository.existsById(id)
        ) {

            return ResponseEntity
                    .status(
                            HttpStatus.NOT_FOUND
                    )
                    .build();
        }


        ordenRepository.deleteById(
                id
        );


        return ResponseEntity.ok()
                .build();
    }


    // =========================================================
    // ÓRDENES POR USUARIO
    // =========================================================

    @GetMapping("/usuario/{idUsuario}")
    public List<OrdenTrabajo> findByOrdenUsuario(
            @PathVariable Integer idUsuario) {

        return ordenRepository
                .findByIdUsuarios(
                        idUsuario
                );
    }


    // =========================================================
    // ÓRDENES POR CLIENTE
    // =========================================================

    @GetMapping("/cliente/{idCliente}")
    public List<OrdenTrabajo> findByOrdenCliente(
            @PathVariable Integer idCliente) {

        return ordenRepository
                .findByIdClientes(
                        idCliente
                );
    }


    // =========================================================
    // ACTUALIZAR ORDEN COMPLETA
    // =========================================================

    private void notificarActualizacion(OrdenTrabajo orden) {
        try {
            ClienteDto cliente = clienteRestClient.findById(orden.getIdClientes());
            UsuarioDto tecnico = usuarioRestClient.findById(orden.getIdUsuarios());
            String servicios = orden.getServicios().stream()
                    .map(Servicio::getTipoServicio)
                    .filter(tipo -> tipo != null && !tipo.isBlank())
                    .distinct().collect(Collectors.joining(", "));
            if (servicios.isBlank()) servicios = "Servicio de control de plagas";

            if (tecnico != null && tecnico.getCorreo() != null && !tecnico.getCorreo().isBlank()) {
                emailService.sendAssignedWorkEmail(tecnico.getCorreo().trim(), tecnico.getNombre(),
                        cliente != null ? cliente.getNombre() : "Cliente", orden.getFecha(),
                        orden.getHora(), orden.getHoraFin(), true);
            }
            if (cliente != null && cliente.getCorreo() != null && !cliente.getCorreo().isBlank()) {
                String nombre = cliente.getPersonaEncargada();
                emailService.sendWorkConfirmationToClient(cliente.getCorreo().trim(),
                        nombre == null || nombre.isBlank() ? cliente.getNombre() : nombre,
                        servicios, orden.getFecha(), orden.getHora(), orden.getHoraFin(), true);
            }
            if (orden.getIdSucursal() != null) {
                SucursalCliente sucursal = sucursalClienteRepository.findById(orden.getIdSucursal()).orElse(null);
                if (sucursal != null && sucursal.getCorreoContacto() != null && !sucursal.getCorreoContacto().isBlank()) {
                    String nombre = sucursal.getPersonaContacto();
                    emailService.sendWorkConfirmationToClient(sucursal.getCorreoContacto().trim(),
                            nombre == null || nombre.isBlank() ? sucursal.getNombre() : nombre,
                            servicios, orden.getFecha(), orden.getHora(), orden.getHoraFin(), true);
                }
            }
        } catch (Exception e) {
            System.err.println("No se pudieron completar las notificaciones de actualización de la orden "
                    + orden.getId() + ": " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(
            @PathVariable Integer id,
            @RequestBody OrdenTrabajo ordenTrabajo) {


        return ordenRepository.findById(id)

                .map(existingOrder -> {

                    existingOrder.setArea(
                            ordenTrabajo.getArea()
                    );

                    existingOrder.setFecha(
                            ordenTrabajo.getFecha()
                    );

                    existingOrder.setHora(
                            ordenTrabajo.getHora()
                    );

                    existingOrder.setHoraFin(
                            ordenTrabajo.getHoraFin()
                    );

                    existingOrder.setIdUsuarios(
                            ordenTrabajo.getIdUsuarios()
                    );

                    existingOrder.setIdClientes(
                            ordenTrabajo.getIdClientes()
                    );

                    existingOrder.setDescripcion(
                            ordenTrabajo.getDescripcion()
                    );

                    existingOrder.setIdSucursal(
                            ordenTrabajo.getIdSucursal()
                    );
                    // Solo cambiar estado si viene informado.
                    // Evita convertirlo accidentalmente en null.
                    if (
                            ordenTrabajo.getEstado()
                                    != null
                    ) {

                        existingOrder.setEstado(
                                ordenTrabajo.getEstado()
                        );
                    }


                    // =================================================
                    // ACTUALIZAR SERVICIOS
                    // =================================================

                    if (
                            ordenTrabajo.getServicios()
                                    != null
                    ) {

                        existingOrder
                                .getServicios()
                                .clear();


                        ordenTrabajo
                                .getServicios()
                                .forEach(servicio -> {

                                    servicio.setOrdenTrabajo(
                                            existingOrder
                                    );

                                    existingOrder
                                            .getServicios()
                                            .add(
                                                    servicio
                                            );
                                });
                    }


                    ordenRepository.save(
                            existingOrder
                    );


                    existingOrder.getServicios().size();
                    org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                            new org.springframework.transaction.support.TransactionSynchronization() {
                                @Override
                                public void afterCommit() {
                                    notificarActualizacion(existingOrder);
                                }
                            });

                    return ResponseEntity.ok(
                            "Orden actualizada con éxito"
                    );
                })

                .orElseGet(() ->
                        ResponseEntity
                                .status(
                                        HttpStatus.NOT_FOUND
                                )
                                .body(
                                        "Orden no encontrada"
                                )
                );
    }


    // =========================================================
    // ACTUALIZAR SOLO ESTADO
    // =========================================================

    @PutMapping("/status/{id}")
    public ResponseEntity<Object> updateStatus(
            @PathVariable Integer id,
            @RequestBody OrdenTrabajo estadoRequest) {

        System.out.println(
                "Actualizar estado de orden: " + id
        );


        if (
                estadoRequest.getEstado()
                        == null
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "El estado es obligatorio"
                    );
        }


        return ordenRepository.findById(id)

                .map(orden -> {

                    orden.setEstado(
                            estadoRequest.getEstado()
                    );


                    ordenRepository.save(
                            orden
                    );


                    return ResponseEntity
                            .ok()
                            .build();
                })

                .orElseGet(() ->
                        ResponseEntity
                                .status(
                                        HttpStatus.NOT_FOUND
                                )
                                .build()
                );
    }


    // =========================================================
    // INFORMACIÓN SIMPLE PARA NOTIFICACIONES/CORREOS
    // =========================================================

    @GetMapping("/simple/{id}")
    public ResponseEntity<Object> findSimpleById(
            @PathVariable Integer id) {

        Optional<OrdenTrabajo> ordenTrabajoOpt =
                ordenRepository.findById(id);


        if (
                ordenTrabajoOpt.isEmpty()
        ) {

            return ResponseEntity
                    .status(
                            HttpStatus.NOT_FOUND
                    )
                    .body(
                            "Orden no encontrada"
                    );
        }


        OrdenTrabajo ordenTrabajo =
                ordenTrabajoOpt.get();


        UsuarioDto usuarioDto =
                usuarioRestClient.findById(
                        ordenTrabajo.getIdUsuarios()
                );


        ClienteDto clienteDto =
                clienteRestClient.findById(
                        ordenTrabajo.getIdClientes()
                );


        var response =
                new Object() {

                    public String usuarioNombre =
                            usuarioDto.getNombre();

                    public String usuarioCorreo =
                            usuarioDto.getCorreo();

                    public String clienteNombre =
                            clienteDto.getNombre();

                    public String clienteCorreo =
                            clienteDto.getCorreo();
                };


        return ResponseEntity.ok(
                response
        );
    }
    // ============================================
// GUARDAR FIRMA DE UNA ORDEN
// ============================================

    public static class FirmaOrdenRequest {
        private String firmaCliente;

        public String getFirmaCliente() {
            return firmaCliente;
        }

        public void setFirmaCliente(String firmaCliente) {
            this.firmaCliente = firmaCliente;
        }
    }

    @PutMapping("/{id}/firma")
    public ResponseEntity<String> guardarFirma(
            @PathVariable Integer id,
            @RequestBody FirmaOrdenRequest request) {

        Optional<OrdenTrabajo> ordenOpt =
                ordenRepository.findById(id);

        if (ordenOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Orden no encontrada");
        }

        OrdenTrabajo ordenExistente = ordenOpt.get();

        if (ordenExistente.getEstado() != EstadoOrdenTrabajo.FINALIZADA) {
            return ResponseEntity
                    .badRequest()
                    .body("La orden solo puede firmarse cuando está finalizada");
        }

        String firma = request.getFirmaCliente();

        if (firma == null || !firma.startsWith(
                "data:image/png;base64,")) {
            return ResponseEntity
                    .badRequest()
                    .body("La firma debe ser una imagen PNG en Base64");
        }

        try {
            String base64 = firma.substring(
                    "data:image/png;base64,".length()
            );

            // Limitar el tamaño antes de decodificar.
            if (base64.length() > 1_400_000) {
                return ResponseEntity
                        .badRequest()
                        .body("La firma es demasiado grande");
            }

            byte[] imagen = java.util.Base64
                    .getDecoder()
                    .decode(base64);

            if (imagen.length < 8 ||
                    imagen[0] != (byte) 0x89 ||
                    imagen[1] != 0x50 ||
                    imagen[2] != 0x4E ||
                    imagen[3] != 0x47 ||
                    imagen[4] != 0x0D ||
                    imagen[5] != 0x0A ||
                    imagen[6] != 0x1A ||
                    imagen[7] != 0x0A) {

                return ResponseEntity
                        .badRequest()
                        .body("El archivo no es un PNG válido");
            }

            OrdenTrabajo orden = ordenOpt.get();

            orden.setFirmaCliente(imagen);
            orden.setFechaFirma(
                    java.time.LocalDateTime.now()
            );

            ordenRepository.save(orden);

            return ResponseEntity.ok(
                    "Firma guardada correctamente"
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body("La firma contiene datos Base64 inválidos");
        }
    }

    // ============================================
    // GUARDAR FIRMA DEL RESPONSABLE (ADMIN)
    // ============================================

    @PutMapping("/{id}/firma-admin")
    public ResponseEntity<String> guardarFirmaAdmin(
            @PathVariable Integer id,
            @RequestBody FirmaOrdenRequest request) {

        Optional<OrdenTrabajo> ordenOpt =
                ordenRepository.findById(id);

        if (ordenOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Orden no encontrada");
        }

        OrdenTrabajo ordenExistente = ordenOpt.get();

        if (ordenExistente.getEstado() != EstadoOrdenTrabajo.FINALIZADA) {
            return ResponseEntity
                    .badRequest()
                    .body("La orden solo puede firmarse cuando está finalizada");
        }

        String firma = request.getFirmaCliente();

        if (firma == null || !firma.startsWith(
                "data:image/png;base64,")) {
            return ResponseEntity
                    .badRequest()
                    .body("La firma debe ser una imagen PNG en Base64");
        }

        try {
            String base64 = firma.substring(
                    "data:image/png;base64,".length()
            );

            if (base64.length() > 1_400_000) {
                return ResponseEntity
                        .badRequest()
                        .body("La firma es demasiado grande");
            }

            byte[] imagen = java.util.Base64
                    .getDecoder()
                    .decode(base64);

            if (imagen.length < 8 ||
                    imagen[0] != (byte) 0x89 ||
                    imagen[1] != 0x50 ||
                    imagen[2] != 0x4E ||
                    imagen[3] != 0x47 ||
                    imagen[4] != 0x0D ||
                    imagen[5] != 0x0A ||
                    imagen[6] != 0x1A ||
                    imagen[7] != 0x0A) {

                return ResponseEntity
                        .badRequest()
                        .body("El archivo no es un PNG válido");
            }

            OrdenTrabajo orden = ordenOpt.get();

            orden.setFirmaAdmin(imagen);
            orden.setFechaFirmaAdmin(
                    java.time.LocalDateTime.now()
            );

            ordenRepository.save(orden);

            return ResponseEntity.ok(
                    "Firma del responsable guardada correctamente"
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body("La firma contiene datos Base64 inválidos");
        }
    }
}
