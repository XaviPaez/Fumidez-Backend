package com.fumidez.plaga.rest;

import com.fumidez.plaga.client.ProductoRestClient;
import com.fumidez.plaga.db.CantidadProductoPlaga;
import com.fumidez.plaga.db.Plaga;
import com.fumidez.plaga.dto.CantidadProductoPlagaDto;
import com.fumidez.plaga.dto.PlagaDto;
import com.fumidez.plaga.dto.ProductoDto;
import com.fumidez.plaga.repository.CantidadProductoPlagaRepository;
import com.fumidez.plaga.repository.PlagaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cantProducPlaga")
@Transactional
@ApplicationScope
public class CantidadProductoPlagaRest {

    @Autowired
    private CantidadProductoPlagaRepository cantidadProductoPlagaRepository;

    @Autowired
    private ProductoRestClient productoRestClient;

    @Autowired
    private PlagaRepository plagaRepository;

    @GetMapping
    public List<CantidadProductoPlaga> findAll() {
        System.out.println("Buscar todos");
        return cantidadProductoPlagaRepository.findAll();

    }

    @GetMapping("/dto")
    public List<CantidadProductoPlagaDto> findAllDto() {
        System.out.println("Buscar todos");
        List<CantidadProductoPlaga> cantidadProductoPlagaRepositoryAll = cantidadProductoPlagaRepository.findAll();

        return cantidadProductoPlagaRepositoryAll.stream()
                .map(productoPlaga -> {
                    ProductoDto productoDto = productoRestClient.findById(productoPlaga.getProductoId());

                    CantidadProductoPlagaDto dto = new CantidadProductoPlagaDto();
                    dto.setId(productoPlaga.getId());
                    dto.setPlaga(PlagaDto.transformarDto(productoPlaga.getPlaga()));
                    dto.setProductoDto(productoDto);

                    return dto;
                })
                .toList();

    }

    @GetMapping("/{id}")
    public ResponseEntity<CantidadProductoPlaga> findById(@PathVariable Integer id) {
        System.out.println("Buscar por id");
        Optional<CantidadProductoPlaga> producto = cantidadProductoPlagaRepository.findById(id);
        return producto.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody CantidadProductoPlaga cantidadProductoPlaga) {
        System.out.println("Crear");
        try {
            Boolean existeplaga = plagaRepository.existsById(cantidadProductoPlaga.getPlaga().getId());
            ProductoDto productoDto = productoRestClient.findById(cantidadProductoPlaga.getProductoId());
            if(existeplaga) {
                cantidadProductoPlagaRepository.save(cantidadProductoPlaga);
                return ResponseEntity.status(HttpStatus.CREATED).body("CantidadProductoPlaga created");
            }else {
                System.out.println("No existe plaga para conectar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            System.out.println("No existe producto para conectar");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody CantidadProductoPlaga cantidadProductoPlaga) {
        System.out.println("Actualizar");
        try {
            Boolean existeplaga = plagaRepository.existsById(cantidadProductoPlaga.getPlaga().getId());
            ProductoDto productoDto = productoRestClient.findById(cantidadProductoPlaga.getProductoId());
            if(existeplaga) {
                return cantidadProductoPlagaRepository.findById(id)
                        .map(pla -> {
                            pla.setPlaga(cantidadProductoPlaga.getPlaga());
                            pla.setProductoId(cantidadProductoPlaga.getProductoId());
                            cantidadProductoPlagaRepository.save(pla);
                            return ResponseEntity.ok().build();
                        })
                        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
            }else {
                System.out.println("No existe plaga para conectar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            System.out.println("No existe producto para conectar");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }


    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        System.out.println("Eliminar");
        if (cantidadProductoPlagaRepository.existsById(id)) {
            cantidadProductoPlagaRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
