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
}