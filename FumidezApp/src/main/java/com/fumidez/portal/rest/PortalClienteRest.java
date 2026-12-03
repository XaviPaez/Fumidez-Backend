package com.fumidez.portal.rest;

import com.distribuida.almacenamiento.db.Foto;
import com.distribuida.almacenamiento.repository.FotoRepository;

import com.fumidez.Factura.db.Factura;
import com.fumidez.Factura.db.FacturaArchivo;
import com.fumidez.Factura.repository.FacturaArchivoRepository;
import com.fumidez.Factura.repository.FacturaRepository;

import com.fumidez.OrdenTrabajo.client.ClienteRestClient;
import com.fumidez.OrdenTrabajo.client.UsuarioRestClient;
import com.fumidez.OrdenTrabajo.db.OrdenTrabajo;
import com.fumidez.OrdenTrabajo.dto.ServicioDto;
import com.fumidez.OrdenTrabajo.repository.OrdenRepository;
import com.fumidez.OrdenTrabajo.db.AgendaTrabajo;
import com.fumidez.OrdenTrabajo.repository.AgendaTrabajoRepository;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.repository.UsuarioRepository;

import com.fumidez.informe.client.FormulariosRestClient;
import com.fumidez.informe.client.PlagasRestClient;
import com.fumidez.informe.db.InformeIpm;
import com.fumidez.informe.db.Procedimineto;
import com.fumidez.informe.db.SanitizacionConfidencial;
import com.fumidez.informe.dto.InformeIpmDto;
import com.fumidez.informe.dto.ProcediminetoDto;
import com.fumidez.informe.dto.SanitizacionConfidencialDto;
import com.fumidez.informe.repository.InformeIpmRepository;

import com.fumidez.portal.dto.PortalFacturaArchivoDto;
import com.fumidez.portal.dto.PortalFacturaDto;
import com.fumidez.portal.dto.PortalFotoDto;
import com.fumidez.portal.dto.PortalInformeDto;
import com.fumidez.portal.dto.PortalAgendaDto;
import com.fumidez.portal.dto.PortalOrdenDto;

import com.fumidez.storage.StorageService;
import com.fumidez.storage.StoredObject;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/portal-cliente")
@RequiredArgsConstructor
public class PortalClienteRest {

    private final UsuarioRepository usuarioRepository;

    private final OrdenRepository ordenRepository;

    private final InformeIpmRepository informeIpmRepository;

    private final FotoRepository fotoRepository;

    private final StorageService storageService;

    private final ClienteRestClient clienteRestClient;

    private final UsuarioRestClient usuarioRestClient;

    private final com.fumidez.informe.client.OrdenRestClient informeOrdenClient;

    private final PlagasRestClient plagasRestClient;

    private final FormulariosRestClient formulariosRestClient;

    private final FacturaRepository facturaRepository;

    private final FacturaArchivoRepository facturaArchivoRepository;

    private final AgendaTrabajoRepository agendaTrabajoRepository;

    @Value("${app.storage.legacy-invoice-root:../Factura/uploads/facturas}")
    private String legacyInvoiceRoot;


    // =========================================================
    // MIS ÓRDENES
    // =========================================================

    @GetMapping("/ordenes")
    public ResponseEntity<?> misOrdenes(
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        List<PortalOrdenDto> ordenes =
                ordenRepository
                        .findByIdClientes(
                                usuario.getClienteId()
                        )
                        .stream()
                        .map(orden ->
                                new PortalOrdenDto(
                                        orden.getId(),
                                        orden.getFecha(),
                                        orden.getHora(),
                                        orden.getHoraFin(),
                                        orden.getNumeroOrden(),
                                        orden.getDescripcion(),
                                        orden.getArea(),
                                        orden.getEstado() != null
                                                ? orden.getEstado().name()
                                                : null,
                                        orden.getFirmaCliente() != null,
                                        orden.getFirmaAdmin() != null
                                )
                        )
                        .toList();


        return ResponseEntity.ok(
                ordenes
        );
    }


    // =========================================================
    // TRABAJOS AGENDADOS (CALENDARIO)
    // =========================================================

    /*
     * Devuelve los trabajos agendados en el calendario
     * para el cliente autenticado, incluso si todavía
     * no se ha generado la orden de trabajo.
     */
    @GetMapping("/agenda")
    public ResponseEntity<?> misAgendamientos(
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        List<PortalAgendaDto> trabajos =
                agendaTrabajoRepository
                        .findByClienteId(
                                usuario.getClienteId()
                        )
                        .stream()
                        .filter(agenda ->
                                agenda.getEstado()
                                        != com.fumidez.OrdenTrabajo.enums.EstadoAgenda.CANCELADO
                        )
                        .sorted(
                                java.util.Comparator
                                        .comparing(AgendaTrabajo::getFecha)
                                        .thenComparing(AgendaTrabajo::getHoraInicio)
                        )
                        .map(agenda ->
                                new PortalAgendaDto(
                                        agenda.getId(),
                                        agenda.getFecha(),
                                        agenda.getHoraInicio(),
                                        agenda.getHoraFin(),
                                        agenda.getTitulo(),
                                        agenda.getDescripcion(),
                                        agenda.getEstado() != null
                                                ? agenda.getEstado().name()
                                                : null,
                                        agenda.getOrdenTrabajoId()
                                )
                        )
                        .toList();


        return ResponseEntity.ok(
                trabajos
        );
    }


    // =========================================================
    // INFORME DE UNA ORDEN
    // =========================================================

    @GetMapping("/ordenes/{ordenId}/informe")
    public ResponseEntity<?> obtenerInformeOrden(
            @PathVariable Integer ordenId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        InformeIpm informe =
                informeIpmRepository
                        .findByIdOrden(
                                orden.getId()
                        )
                        .orElse(null);


        if (informe == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La orden todavía no tiene un informe asociado"
                    );
        }


        PortalInformeDto dto =
                new PortalInformeDto(
                        informe.getId(),
                        informe.getNumFactura(),
                        informe.getObservacion(),
                        informe.getRecomendaciones(),
                        informe.getFrecuencia(),
                        informe.getPrecio(),
                        informe.getTiempo(),
                        informe.getIdOrden()
                );


        return ResponseEntity.ok(
                dto
        );
    }


    // =========================================================
    // FOTOS DEL INFORME DE UNA ORDEN
    // =========================================================

    @GetMapping("/ordenes/{ordenId}/informe/fotos")
    public ResponseEntity<?> obtenerFotosInforme(
            @PathVariable Integer ordenId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);


        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        InformeIpm informe =
                informeIpmRepository
                        .findByIdOrden(
                                orden.getId()
                        )
                        .orElse(null);


        if (informe == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La orden no tiene un informe asociado"
                    );
        }


        List<PortalFotoDto> fotos =
                fotoRepository
                        .findByIdInforme(
                                informe.getId()
                        )
                        .stream()
                        .map(foto ->
                                new PortalFotoDto(
                                        foto.getId(),
                                        foto.getNombre(),
                                        foto.getMimeType(),
                                        foto.getPieImagen(),

                                        "/portal-cliente/ordenes/"
                                                + orden.getId()
                                                + "/informe/fotos/"
                                                + foto.getId()
                                                + "/contenido"
                                )
                        )
                        .toList();


        return ResponseEntity.ok(
                fotos
        );
    }


    // =========================================================
    // CONTENIDO SEGURO DE UNA FOTO
    // =========================================================

    @GetMapping(
            "/ordenes/{ordenId}/informe/fotos/{fotoId}/contenido"
    )
    public ResponseEntity<?> obtenerContenidoFoto(
            @PathVariable Integer ordenId,
            @PathVariable Integer fotoId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);


        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        // =====================================================
        // VALIDAR ORDEN
        // =====================================================

        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        // =====================================================
        // VALIDAR INFORME
        // =====================================================

        InformeIpm informe =
                informeIpmRepository
                        .findByIdOrden(
                                orden.getId()
                        )
                        .orElse(null);


        if (informe == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "Informe no encontrado"
                    );
        }


        // =====================================================
        // BUSCAR FOTO
        // =====================================================

        Foto foto =
                fotoRepository
                        .findById(fotoId)
                        .orElse(null);


        if (foto == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "Foto no encontrada"
                    );
        }


        // =====================================================
        // VALIDAR QUE LA FOTO SEA DEL INFORME
        // =====================================================

        if (
                foto.getIdInforme() == null
                        ||
                        !foto.getIdInforme()
                                .equals(
                                        informe.getId()
                                )
        ) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta fotografía"
                    );
        }


        // =====================================================
        // MIME TYPE
        // =====================================================

        String mime =
                foto.getMimeType() == null
                        ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                        : foto.getMimeType();


        // =====================================================
        // FOTO EN STORAGE
        // =====================================================

        if (
                foto.getStorageKey() != null
                        &&
                        !foto.getStorageKey().isBlank()
        ) {

            StoredObject stored =
                    storageService.load(
                            foto.getStorageKey(),
                            mime,
                            foto.getNombre()
                    );


            return ResponseEntity
                    .ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    mime
                            )
                    )
                    .contentLength(
                            stored.size()
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(
                                    foto.getNombre()
                            )
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    stored.inputStream()
                            )
                    );
        }


        // =====================================================
        // COMPATIBILIDAD FOTOS ANTIGUAS BASE64
        // =====================================================

        if (
                foto.getFotoBase64() != null
                        &&
                        !foto.getFotoBase64().isBlank()
        ) {

            byte[] bytes =
                    Base64
                            .getDecoder()
                            .decode(
                                    foto.getFotoBase64()
                            );


            return ResponseEntity
                    .ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    mime
                            )
                    )
                    .contentLength(
                            bytes.length
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(
                                    foto.getNombre()
                            )
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    new ByteArrayInputStream(
                                            bytes
                                    )
                            )
                    );
        }


        return ResponseEntity
                .notFound()
                .build();
    }


    // =========================================================
    // DETALLE COMPLETO DE LA ORDEN (PARA PDF)
    // =========================================================

    @GetMapping("/ordenes/{ordenId}/detalle")
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerDetalleOrden(
            @PathVariable Integer ordenId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        com.fumidez.OrdenTrabajo.dto.OrdenDto ordenDto =
                new com.fumidez.OrdenTrabajo.dto.OrdenDto();

        ordenDto.setId(orden.getId());
        ordenDto.setIdSucursal(orden.getIdSucursal());
        ordenDto.setEstado(
                orden.getEstado() != null
                        ? orden.getEstado().name()
                        : null
        );
        ordenDto.setFecha(orden.getFecha());
        ordenDto.setHora(orden.getHora());
        ordenDto.setHoraFin(orden.getHoraFin());
        ordenDto.setNumeroOrden(orden.getNumeroOrden());
        ordenDto.setDescripcion(orden.getDescripcion());
        ordenDto.setArea(orden.getArea());
        ordenDto.setFechaFirma(orden.getFechaFirma());

        if (orden.getIdUsuarios() != null) {
            ordenDto.setUsuario(
                    usuarioRestClient.findById(
                            orden.getIdUsuarios()
                    )
            );
        }

        if (orden.getIdClientes() != null) {
            ordenDto.setCliente(
                    clienteRestClient.findById(
                            orden.getIdClientes()
                    )
            );
        }

        if (orden.getFirmaCliente() != null) {
            ordenDto.setFirmaCliente(
                    "data:image/png;base64,"
                            + Base64.getEncoder()
                            .encodeToString(
                                    orden.getFirmaCliente()
                            )
            );
        }

        ordenDto.setFechaFirmaAdmin(orden.getFechaFirmaAdmin());

        if (orden.getFirmaAdmin() != null) {
            ordenDto.setFirmaAdmin(
                    "data:image/png;base64,"
                            + Base64.getEncoder()
                            .encodeToString(
                                    orden.getFirmaAdmin()
                            )
            );
        }

        List<ServicioDto> serviciosDto =
                orden.getServicios()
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
                        .collect(Collectors.toList());

        ordenDto.setServicios(serviciosDto);


        return ResponseEntity.ok(ordenDto);
    }


    // =========================================================
    // INFORME COMPLETO DE UNA ORDEN (PARA PDF)
    // =========================================================

    @GetMapping("/ordenes/{ordenId}/informe/dto")
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerInformeCompletoOrden(
            @PathVariable Integer ordenId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        InformeIpm informe =
                informeIpmRepository
                        .findByIdOrden(orden.getId())
                        .orElse(null);


        if (informe == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La orden todavía no tiene un informe asociado"
                    );
        }


        InformeIpmDto informeDto =
                new InformeIpmDto();

        informeDto.setId(informe.getId());
        informeDto.setNumFactura(informe.getNumFactura());
        informeDto.setObservacion(informe.getObservacion());
        informeDto.setRecomendaciones(informe.getRecomendaciones());
        informeDto.setFrecuencia(informe.getFrecuencia());
        informeDto.setPrecio(informe.getPrecio());
        informeDto.setTiempo(informe.getTiempo());

        informeDto.setOrdenDto(
                informeOrdenClient.findById(
                        informe.getIdOrden()
                )
        );

        informeDto.setFormularioIpmDtos(
                formulariosRestClient.findByIdInforme(
                        informe.getId()
                )
        );

        informeDto.setPlagaDtos(
                plagasRestClient.findByIdInforme(
                        informe.getId()
                )
        );

        List<ProcediminetoDto> procedimientoDtos =
                informe.getProcediminetos()
                        .stream()
                        .map(procedimiento -> {
                            ProcediminetoDto dto =
                                    new ProcediminetoDto();
                            dto.setId(procedimiento.getId());
                            dto.setTipoProcedimiento(
                                    procedimiento.getTipoProcedimiento()
                            );
                            return dto;
                        })
                        .toList();

        informeDto.setProcedimientoDtos(procedimientoDtos);

        SanitizacionConfidencial sanitizacion =
                informe.getSanitizacionConfidencial();

        if (sanitizacion != null) {

            SanitizacionConfidencialDto sanitizacionDto =
                    new SanitizacionConfidencialDto();

            sanitizacionDto.setId(sanitizacion.getId());
            sanitizacionDto.setAreaInterna(sanitizacion.getAreaInterna());
            sanitizacionDto.setAreaExterna(sanitizacion.getAreaExterna());
            sanitizacionDto.setAreaOpc1(sanitizacion.getAreaOpc1());
            sanitizacionDto.setAreaOpc2(sanitizacion.getAreaOpc2());
            sanitizacionDto.setAreaNombreOpc1(sanitizacion.getAreaNombreOpc1());
            sanitizacionDto.setAreaNombreOpc2(sanitizacion.getAreaNombreOpc2());

            informeDto.setSanitizacionConfidencialDto(sanitizacionDto);
        }


        return ResponseEntity.ok(informeDto);
    }


    // =========================================================
    // FACTURA ASOCIADA A UNA ORDEN
    // =========================================================

    @GetMapping("/ordenes/{ordenId}/factura")
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerFacturaOrden(
            @PathVariable Integer ordenId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        Factura factura =
                facturaRepository
                        .findByIdOrden(orden.getId())
                        .orElse(null);


        if (factura == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La orden todavía no tiene una factura asociada"
                    );
        }


        List<PortalFacturaArchivoDto> archivos =
                factura.getArchivos()
                        .stream()
                        .map(archivo ->
                                new PortalFacturaArchivoDto(
                                        archivo.getId(),
                                        archivo.getNombreArchivo(),
                                        archivo.getTipoArchivo(),
                                        archivo.getTamanioArchivo()
                                )
                        )
                        .toList();


        return ResponseEntity.ok(
                new PortalFacturaDto(
                        factura.getId(),
                        factura.getNombreCliente(),
                        factura.getTotalFactura(),
                        factura.getFechaEmision(),
                        factura.getFechaVencimiento(),
                        factura.getEstadoFactura(),
                        archivos
                )
        );
    }


    // =========================================================
    // CONTENIDO SEGURO DE UN ARCHIVO DE FACTURA
    // =========================================================

    @GetMapping(
            "/ordenes/{ordenId}/factura/archivos/{archivoId}/contenido"
    )
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerContenidoArchivoFactura(
            @PathVariable Integer ordenId,
            @PathVariable Integer archivoId,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar esta orden"
                    );
        }


        Factura factura =
                facturaRepository
                        .findByIdOrden(orden.getId())
                        .orElse(null);


        if (factura == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            "La orden no tiene una factura asociada"
                    );
        }


        FacturaArchivo archivo =
                facturaArchivoRepository
                        .findById(archivoId)
                        .orElse(null);


        if (
                archivo == null
                        ||
                        archivo.getFactura() == null
                        ||
                        !archivo.getFactura()
                                .getId()
                                .equals(factura.getId())
        ) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para consultar este archivo"
                    );
        }


        String mime =
                archivo.getTipoArchivo() == null
                        ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                        : archivo.getTipoArchivo();


        try {

            // =====================================================
            // ARCHIVO EN STORAGE
            // =====================================================

            if (
                    archivo.getStorageKey() != null
                            &&
                            !archivo.getStorageKey().isBlank()
            ) {

                StoredObject stored =
                        storageService.load(
                                archivo.getStorageKey(),
                                mime,
                                archivo.getNombreArchivo()
                        );


                return ResponseEntity
                        .ok()
                        .contentType(
                                MediaType.parseMediaType(mime)
                        )
                        .contentLength(stored.size())
                        .header(
                                HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\""
                                        + safeName(archivo.getNombreArchivo())
                                        + "\""
                        )
                        .body(
                                new InputStreamResource(
                                        stored.inputStream()
                                )
                        );
            }


            // =====================================================
            // COMPATIBILIDAD FACTURAS HISTÓRICAS
            // =====================================================

            Path root =
                    Path.of(legacyInvoiceRoot)
                            .toAbsolutePath()
                            .normalize();

            Path legacy =
                    root.resolve(
                            archivo.getNombreArchivoServidor()
                    ).normalize();

            if (
                    !legacy.startsWith(root)
                            ||
                            !Files.exists(legacy)
            ) {

                return ResponseEntity
                        .notFound()
                        .build();
            }


            return ResponseEntity
                    .ok()
                    .contentType(
                            MediaType.parseMediaType(mime)
                    )
                    .contentLength(Files.size(legacy))
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(archivo.getNombreArchivo())
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    Files.newInputStream(legacy)
                            )
                    );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // FIRMA DEL CLIENTE EN SU ORDEN
    // =========================================================

    public static class FirmaClienteRequest {
        private String firmaCliente;

        public String getFirmaCliente() {
            return firmaCliente;
        }

        public void setFirmaCliente(String firmaCliente) {
            this.firmaCliente = firmaCliente;
        }
    }

    @PutMapping("/ordenes/{ordenId}/firma")
    public ResponseEntity<?> guardarFirmaCliente(
            @PathVariable Integer ordenId,
            @RequestBody FirmaClienteRequest request,
            Authentication authentication
    ) {

        Usuario usuario =
                obtenerUsuarioCliente(authentication);

        if (usuario == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "Usuario CLIENTE no autorizado"
                    );
        }


        OrdenTrabajo orden =
                obtenerOrdenCliente(
                        ordenId,
                        usuario
                );


        if (orden == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            "No tiene autorización para firmar esta orden"
                    );
        }


        if (
                orden.getEstado()
                        != com.fumidez.OrdenTrabajo.enums.EstadoOrdenTrabajo.FINALIZADA
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "La orden solo puede firmarse cuando está finalizada"
                    );
        }


        String firma = request.getFirmaCliente();

        if (
                firma == null
                        ||
                        !firma.startsWith("data:image/png;base64,")
        ) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "La firma debe ser una imagen PNG en Base64"
                    );
        }


        try {

            String base64 =
                    firma.substring(
                            "data:image/png;base64,".length()
                    );

            if (base64.length() > 1_400_000) {
                return ResponseEntity
                        .badRequest()
                        .body("La firma es demasiado grande");
            }

            byte[] imagen =
                    Base64.getDecoder().decode(base64);

            if (
                    imagen.length < 8
                            ||
                            imagen[0] != (byte) 0x89
                            ||
                            imagen[1] != 0x50
                            ||
                            imagen[2] != 0x4E
                            ||
                            imagen[3] != 0x47
                            ||
                            imagen[4] != 0x0D
                            ||
                            imagen[5] != 0x0A
                            ||
                            imagen[6] != 0x1A
                            ||
                            imagen[7] != 0x0A
            ) {

                return ResponseEntity
                        .badRequest()
                        .body("El archivo no es un PNG válido");
            }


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
                    .body(
                            "La firma contiene datos Base64 inválidos"
                    );
        }
    }


    // =========================================================
    // OBTENER USUARIO CLIENTE AUTENTICADO
    // =========================================================

    private Usuario obtenerUsuarioCliente(
            Authentication authentication
    ) {

        if (
                authentication == null
                        ||
                        authentication.getName() == null
        ) {

            return null;
        }


        Usuario usuario =
                usuarioRepository
                        .findByCorreo(
                                authentication.getName()
                        );


        if (usuario == null) {

            return null;
        }


        if (
                usuario.getTipo() == null
                        ||
                        !usuario.getTipo()
                                .equalsIgnoreCase(
                                        "CLIENTE"
                                )
        ) {

            return null;
        }


        if (
                usuario.getClienteId() == null
        ) {

            return null;
        }


        return usuario;
    }


    // =========================================================
    // VALIDAR ORDEN DEL CLIENTE
    // =========================================================

    private OrdenTrabajo obtenerOrdenCliente(
            Integer ordenId,
            Usuario usuario
    ) {

        OrdenTrabajo orden =
                ordenRepository
                        .findById(
                                ordenId
                        )
                        .orElse(null);


        if (orden == null) {

            return null;
        }


        if (
                orden.getIdClientes() == null
                        ||
                        !orden.getIdClientes()
                                .equals(
                                        usuario.getClienteId()
                                )
        ) {

            return null;
        }


        return orden;
    }


    // =========================================================
    // NOMBRE SEGURO
    // =========================================================

    private String safeName(
            String name
    ) {

        if (name == null) {

            return "archivo";
        }


        return name.replace(
                "\"",
                ""
        );
    }

}
