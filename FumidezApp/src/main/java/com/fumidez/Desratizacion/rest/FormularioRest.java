package com.fumidez.Desratizacion.rest;

import com.fumidez.Desratizacion.db.FormularioIPM;
import com.fumidez.Desratizacion.repository.FormularioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/formulario")
@Transactional
@ApplicationScope
public class FormularioRest {

    @Autowired
    private FormularioRepository formularioRepository;



    @GetMapping
    public List<FormularioIPM> findAll() {
        return  formularioRepository.findAll();
    }

    @GetMapping("/informe/{id}")
    public List<FormularioIPM>  findByIdInforme(@PathVariable Integer id) {
        return formularioRepository.findByInformeId(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormularioIPM> findById(@PathVariable Integer id) {
        Optional<FormularioIPM> cliente= formularioRepository.findById(id);
        return cliente.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }


    @PostMapping
    public ResponseEntity<FormularioIPM> create(@RequestBody FormularioIPM formularioIPM) {
        FormularioIPM formulario = formularioRepository.save(formularioIPM);
        return ResponseEntity.status(HttpStatus.CREATED).body(formulario);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (formularioRepository.existsById(id)) {
            formularioRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Integer id, @RequestBody FormularioIPM formulario) {
        return formularioRepository.findById(id)
                .map(existingFormulario -> {
                    existingFormulario.setTipoIdentificadorCordon(formulario.getTipoIdentificadorCordon());
                    existingFormulario.setConsumo(formulario.getConsumo());
                    existingFormulario.setUbicacion(formulario.getUbicacion());
                    existingFormulario.setObservaciones(formulario.getObservaciones());
                    existingFormulario.setReemplazoPega(formulario.getReemplazoPega());
                    existingFormulario.setReemplazoCebo(formulario.getReemplazoCebo());
                    existingFormulario.setCsp(formulario.getCsp());
                    formularioRepository.save(existingFormulario);
                    return ResponseEntity.ok("Orden actualizada con éxito");
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Orden no encontrada"));
    }
}
