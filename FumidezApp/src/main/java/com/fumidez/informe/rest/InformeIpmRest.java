package com.fumidez.informe.rest;

import com.fumidez.informe.client.FormulariosRestClient;
import com.fumidez.informe.client.OrdenRestClient;
import com.fumidez.informe.client.PlagasRestClient;
import com.fumidez.informe.db.InformeIpm;
import com.fumidez.informe.db.Procedimineto;
import com.fumidez.informe.db.SanitizacionConfidencial;
import com.fumidez.informe.dto.*;
import com.fumidez.informe.repository.InformeIpmRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/informe")
@Transactional
@ApplicationScope
public class InformeIpmRest {

    @Autowired
    private InformeIpmRepository informeIpmRepository;
    @Autowired
    private OrdenRestClient ordenRestClient;
    @Autowired
    private PlagasRestClient plagasRestClient;
    @Autowired
    private FormulariosRestClient formulariosRestClient;
    @Autowired
    private com.fumidez.plaga.Service.PlagaService plagaService;
    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @GetMapping
    public List<InformeIpm> findAll() {
        return informeIpmRepository.findAll();
    }

    @GetMapping("/informes")
    public List<InformeIpmDto> findAllDtos() {

        List<InformeIpm> informes = informeIpmRepository.findAll();

        return informes.stream()
                .map(informeIpm -> {

                    List<PlagaDto> plagaDtos = plagasRestClient.findByIdInforme(informeIpm.getId());
                    List<FormularioIpmDto> formularioIpmDtos = formulariosRestClient.findByIdInforme(informeIpm.getId());
                    OrdenDto ordenDto = ordenRestClient.findById(informeIpm.getIdOrden());

                    InformeIpmDto informeIpmDto = new InformeIpmDto();

                    informeIpmDto.setId(informeIpm.getId());
                    informeIpmDto.setNumFactura(informeIpm.getNumFactura());
                    informeIpmDto.setObservacion(informeIpm.getObservacion());
                    informeIpmDto.setRecomendaciones(informeIpm.getRecomendaciones());
                    informeIpmDto.setFrecuencia(informeIpm.getFrecuencia());
                    informeIpmDto.setPrecio(informeIpm.getPrecio());
                    informeIpmDto.setTiempo(informeIpm.getTiempo());
                    informeIpmDto.setFirmaCliente(informeIpm.getFirmaCliente());
                    informeIpmDto.setFirmaTecnico(informeIpm.getFirmaTecnico());

                    informeIpmDto.setOrdenDto(ordenDto);
                    informeIpmDto.setFormularioIpmDtos(formularioIpmDtos);
                    informeIpmDto.setPlagaDtos(plagaDtos);

                    List<ProcediminetoDto> procediminetoDtos =
                            informeIpm.getProcediminetos().stream().
                                    map(procedimiento ->{
                                        ProcediminetoDto procediminetoDto = new ProcediminetoDto();
                                        procediminetoDto.setId(procedimiento.getId());
                                        procediminetoDto.setTipoProcedimiento(procedimiento.getTipoProcedimiento());
                                        return procediminetoDto;
                                    }).toList();
                    informeIpmDto.setProcedimientoDtos(procediminetoDtos);
                    SanitizacionConfidencial sanitizacion = informeIpm.getSanitizacionConfidencial(); // Cambiado a uno a uno
                    if (sanitizacion != null) {
                        SanitizacionConfidencialDto sanitizacionConfidencialDto = new SanitizacionConfidencialDto();
                        sanitizacionConfidencialDto.setId(sanitizacion.getId());
                        sanitizacionConfidencialDto.setAreaInterna(sanitizacion.getAreaInterna());
                        sanitizacionConfidencialDto.setAreaExterna(sanitizacion.getAreaExterna());
                        sanitizacionConfidencialDto.setAreaOpc1(sanitizacion.getAreaOpc1());
                        sanitizacionConfidencialDto.setAreaOpc2(sanitizacion.getAreaOpc2());
                        sanitizacionConfidencialDto.setAreaNombreOpc1(sanitizacion.getAreaNombreOpc1());
                        sanitizacionConfidencialDto.setAreaNombreOpc2(sanitizacion.getAreaNombreOpc2());
                        informeIpmDto.setSanitizacionConfidencialDto(sanitizacionConfidencialDto); // Cambiado a un solo objeto
                    }

                    return informeIpmDto;
                }).toList();
    }

    /*@GetMapping("/{id}")
    public ResponseEntity<InformeIpm> findById(@PathVariable Integer id) {
        Optional<InformeIpm> informeIpm = informeIpmRepository.findById(id);
        return informeIpm.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }*/

    @GetMapping("/{id}")
    public ResponseEntity<InformeIpmDto> findByIdDto(@PathVariable Integer id) {
        Optional<InformeIpm> informeIpm = informeIpmRepository.findById(id);
        if (informeIpm.isPresent()) {
            InformeIpm informe = informeIpm.get();
            List<PlagaDto> plagaDtos = plagasRestClient.findByIdInforme(informe.getId());
            List<FormularioIpmDto> formularioIpmDtos = formulariosRestClient.findByIdInforme(informe.getId());
            OrdenDto ordenDto = ordenRestClient.findById(informe.getIdOrden());
            InformeIpmDto informeIpmDto = new InformeIpmDto();

            informeIpmDto.setId(informe.getId());
            informeIpmDto.setNumFactura(informe.getNumFactura());
            informeIpmDto.setObservacion(informe.getObservacion());
            informeIpmDto.setRecomendaciones(informe.getRecomendaciones());
            informeIpmDto.setFrecuencia(informe.getFrecuencia());
            informeIpmDto.setPrecio(informe.getPrecio());
            informeIpmDto.setTiempo(informe.getTiempo());
            informeIpmDto.setFirmaCliente(informe.getFirmaCliente());
            informeIpmDto.setFirmaTecnico(informe.getFirmaTecnico());

            informeIpmDto.setOrdenDto(ordenDto);
            informeIpmDto.setFormularioIpmDtos(formularioIpmDtos);
            informeIpmDto.setPlagaDtos(plagaDtos);

            List<ProcediminetoDto> procediminetoDtos =
                    informe.getProcediminetos().stream().
                            map(procedimiento ->{
                                ProcediminetoDto procediminetoDto = new ProcediminetoDto();
                                procediminetoDto.setId(procedimiento.getId());
                                procediminetoDto.setTipoProcedimiento(procedimiento.getTipoProcedimiento());
                                return procediminetoDto;
                            }).toList();
            informeIpmDto.setProcedimientoDtos(procediminetoDtos);
            SanitizacionConfidencial sanitizacion = informe.getSanitizacionConfidencial(); // Cambiado a uno a uno
            if (sanitizacion != null) {
                SanitizacionConfidencialDto sanitizacionConfidencialDto = new SanitizacionConfidencialDto();
                sanitizacionConfidencialDto.setId(sanitizacion.getId());
                sanitizacionConfidencialDto.setAreaInterna(sanitizacion.getAreaInterna());
                sanitizacionConfidencialDto.setAreaExterna(sanitizacion.getAreaExterna());
                sanitizacionConfidencialDto.setAreaOpc1(sanitizacion.getAreaOpc1());
                sanitizacionConfidencialDto.setAreaOpc2(sanitizacion.getAreaOpc2());
                sanitizacionConfidencialDto.setAreaNombreOpc1(sanitizacion.getAreaNombreOpc1());
                sanitizacionConfidencialDto.setAreaNombreOpc2(sanitizacion.getAreaNombreOpc2());
                informeIpmDto.setSanitizacionConfidencialDto(sanitizacionConfidencialDto); // Cambiado a un solo objeto
            }
            return ResponseEntity.ok(informeIpmDto);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody InformeIpm informeIpm) {
        try {
            if (informeIpm.getProcediminetos() != null) {
                for (Procedimineto procedimineto : informeIpm.getProcediminetos()) {
                    procedimineto.setInformeIpm(informeIpm);
                    procedimineto.setTipoProcedimiento(procedimineto.getTipoProcedimiento());
                }
            }
            informeIpmRepository.save(informeIpm);
            return ResponseEntity.status(HttpStatus.CREATED).body("informeIpm created");
        } catch (Exception e) {
            System.out.println("Error al crear informeIpm");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

    }

    @PostMapping("/plagas")
    public ResponseEntity<InformeIpm> createWithPlagas(
            @RequestBody InformeIpmDto informeIpmDto) {

        InformeIpm informeIpm = InformeIpmDto.convertirDto(informeIpmDto);

        informeIpmRepository.save(informeIpm);

        List<PlagaDto> plagas = informeIpmDto.getPlagaDtos().stream()
                .map(plagaDto -> {
                    plagaDto.setInformeId(informeIpm.getId());
                    return plagaDto;
                })
                .toList();

        plagasRestClient.createList(plagas);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(informeIpm);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody InformeIpm informeIpm) {
        return informeIpmRepository.findById(id)
                .map(ipm -> {
                    ipm.setPrecio(informeIpm.getPrecio());
                    ipm.setFrecuencia(informeIpm.getFrecuencia());
                    ipm.setObservacion(informeIpm.getObservacion());
                    ipm.setNumFactura(informeIpm.getNumFactura());
                    informeIpmRepository.save(ipm);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (informeIpmRepository.existsById(id)) {
            informeIpmRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    @GetMapping("/orden/{idOrden}")
    public ResponseEntity<?> findByIdOrden(
            @PathVariable Integer idOrden
    ) {

        return informeIpmRepository
                .findByIdOrden(idOrden)
                .map(informe -> {

                    InformeIpmDto dto = new InformeIpmDto();

                    dto.setId(informe.getId());
                    dto.setNumFactura(informe.getNumFactura());
                    dto.setObservacion(informe.getObservacion());
                    dto.setRecomendaciones(informe.getRecomendaciones());
                    dto.setFrecuencia(informe.getFrecuencia());
                    dto.setPrecio(informe.getPrecio());
                    dto.setTiempo(informe.getTiempo());

                    return ResponseEntity.ok(dto);
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    // ============================================
    // ACTUALIZACIÓN COMPLETA DEL INFORME
    // ============================================

    /*
     * Actualiza todos los datos editables del informe:
     * campos generales, procedimientos, sanitización
     * y plagas (con ajuste correcto de inventario).
     */
    @PutMapping("/{id}/completo")
    public ResponseEntity<Object> updateCompleto(
            @PathVariable Integer id,
            @RequestBody InformeIpmDto dto) {

        Optional<InformeIpm> informeOpt =
                informeIpmRepository.findById(id);

        if (informeOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        InformeIpm ipm = informeOpt.get();

        // =================================================
        // CAMPOS GENERALES
        // =================================================

        ipm.setNumFactura(dto.getNumFactura());
        ipm.setObservacion(dto.getObservacion());
        ipm.setRecomendaciones(dto.getRecomendaciones());
        ipm.setFrecuencia(dto.getFrecuencia());
        ipm.setPrecio(dto.getPrecio());
        ipm.setTiempo(dto.getTiempo());

        // =================================================
        // PROCEDIMIENTOS (se reemplazan completos)
        // =================================================

        ipm.getProcediminetos().clear();

        if (dto.getProcedimientoDtos() != null) {

            for (ProcediminetoDto procedimientoDto :
                    dto.getProcedimientoDtos()) {

                if (procedimientoDto.getTipoProcedimiento()
                        == null) {
                    continue;
                }

                Procedimineto procedimiento =
                        new Procedimineto();

                procedimiento.setTipoProcedimiento(
                        procedimientoDto.getTipoProcedimiento()
                );

                procedimiento.setInformeIpm(ipm);

                ipm.getProcediminetos().add(procedimiento);
            }
        }

        // =================================================
        // SANITIZACIÓN CONFIDENCIAL
        // =================================================

        SanitizacionConfidencialDto sanitizacionDto =
                dto.getSanitizacionConfidencialDto();

        if (sanitizacionDto != null) {

            SanitizacionConfidencial sanitizacion =
                    ipm.getSanitizacionConfidencial();

            if (sanitizacion == null) {

                sanitizacion =
                        new SanitizacionConfidencial();

                sanitizacion.setInformeIpm(ipm);

                ipm.setSanitizacionConfidencial(sanitizacion);
            }

            sanitizacion.setAreaInterna(
                    sanitizacionDto.getAreaInterna()
            );
            sanitizacion.setAreaExterna(
                    sanitizacionDto.getAreaExterna()
            );
            sanitizacion.setAreaOpc1(
                    sanitizacionDto.getAreaOpc1()
            );
            sanitizacion.setAreaOpc2(
                    sanitizacionDto.getAreaOpc2()
            );
            sanitizacion.setAreaNombreOpc1(
                    sanitizacionDto.getAreaNombreOpc1()
            );
            sanitizacion.setAreaNombreOpc2(
                    sanitizacionDto.getAreaNombreOpc2()
            );
        }

        informeIpmRepository.save(ipm);

        // =================================================
        // PLAGAS (con ajuste correcto de inventario)
        // =================================================

        if (dto.getPlagaDtos() != null) {

            List<com.fumidez.plaga.dto.PlagaDto> plagasLocales =
                    dto.getPlagaDtos().stream()
                            .filter(plagaDto ->
                                    plagaDto.getTipoPlaga() != null
                                            && !plagaDto.getTipoPlaga().isBlank()
                            )
                            .map(plagaDto -> {

                                plagaDto.setInformeId(ipm.getId());
                                plagaDto.setId(null);

                                if (plagaDto
                                        .getCantidadProductoPlaga()
                                        != null) {

                                    plagaDto.getCantidadProductoPlaga()
                                            .forEach(cantidad ->
                                                    cantidad.setId(null)
                                            );
                                }

                                return objectMapper.convertValue(
                                        plagaDto,
                                        com.fumidez.plaga.dto.PlagaDto.class
                                );
                            })
                            .toList();

            plagaService.reemplazarPlagasDeInforme(
                    ipm.getId(),
                    plagasLocales
            );
        }

        return ResponseEntity.ok().build();
    }

    // ============================================
    // GUARDAR FIRMAS DEL INFORME (IN SITU)
    // ============================================

    public static class FirmaInformeRequest {
        private String firma;

        public String getFirma() {
            return firma;
        }

        public void setFirma(String firma) {
            this.firma = firma;
        }
    }

    @PutMapping("/{id}/firma-cliente")
    public ResponseEntity<String> guardarFirmaCliente(
            @PathVariable Integer id,
            @RequestBody FirmaInformeRequest request) {
        return guardarFirma(id, request, true);
    }

    @PutMapping("/{id}/firma-tecnico")
    public ResponseEntity<String> guardarFirmaTecnico(
            @PathVariable Integer id,
            @RequestBody FirmaInformeRequest request) {
        return guardarFirma(id, request, false);
    }

    private ResponseEntity<String> guardarFirma(
            Integer id,
            FirmaInformeRequest request,
            boolean esCliente) {

        Optional<InformeIpm> informeOpt =
                informeIpmRepository.findById(id);

        if (informeOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Informe no encontrado");
        }

        String firma = request.getFirma();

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
                    imagen[3] != 0x47) {

                return ResponseEntity
                        .badRequest()
                        .body("El archivo no es un PNG válido");
            }

            InformeIpm informe = informeOpt.get();

            if (esCliente) {
                informe.setFirmaCliente(imagen);
                informe.setFechaFirmaCliente(
                        java.time.LocalDateTime.now()
                );
            } else {
                informe.setFirmaTecnico(imagen);
                informe.setFechaFirmaTecnico(
                        java.time.LocalDateTime.now()
                );
            }

            informeIpmRepository.save(informe);

            return ResponseEntity.ok(
                    esCliente
                            ? "Firma del cliente guardada correctamente"
                            : "Firma del técnico guardada correctamente"
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body("La firma contiene datos Base64 inválidos");
        }
    }
}

