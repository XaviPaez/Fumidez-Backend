package com.fumidez.plaga.rest;

import com.fumidez.plaga.Service.PlagaService;
import com.fumidez.plaga.client.ProductoRestClient;
import com.fumidez.plaga.db.CantidadProductoPlaga;
import com.fumidez.plaga.db.Plaga;
import com.fumidez.plaga.dto.CantidadProductoDto;
import com.fumidez.plaga.dto.PlagaDto;
import com.fumidez.plaga.repository.PlagaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/plaga")
@RequiredArgsConstructor
public class PlagaRest {

    @Autowired
    private PlagaRepository plagaRepository;

    @Autowired
    private ProductoRestClient productoRestClient;

    @Autowired
    private PlagaService plagaService;

    @GetMapping
    public List<Plaga> findAll() {
        System.out.println("Buscar todos");
        return plagaRepository.findAll();

    }

    @GetMapping("/{id}")
    public ResponseEntity<Plaga> findById(@PathVariable Integer id) {
        System.out.println("Buscar por id");
        Optional<Plaga> producto = plagaRepository.findById(id);
        return producto.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/idInforme/{id}")
    public List<PlagaDto> findByIdInforme(@PathVariable Integer id) {
        System.out.println("Buscar por id informe");
        List<Plaga> plagas = plagaRepository.findByInformeId(id);

        return  plagas.stream().map(
                plaga -> {
                    PlagaDto plagaDto = new PlagaDto();
                    plagaDto.setId(plaga.getId());
                    plagaDto.setInformeId(plaga.getInformeId());
                    plagaDto.setTipoPlaga(plaga.getTipoPlaga());
                    List<CantidadProductoDto> cantidadProductoDto = plaga.getCantidadProductoPlaga()
                            .stream().map( cantidad->{
                                CantidadProductoDto cantidadDto = new CantidadProductoDto();
                                cantidadDto.setId(cantidad.getId());
                                cantidadDto.setCantidadProducto(cantidad.getCantidadProducto());
                                cantidadDto.setProductoDto(productoRestClient.findById(cantidad.getProductoId()));
                                return cantidadDto;
                            }).toList();
                    plagaDto.setCantidadProductoPlaga(cantidadProductoDto);
                    return plagaDto;
                }
        ).toList();
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody Plaga plaga) {
        System.out.println("Crear");
        try {
            plagaRepository.save(plaga);
            return ResponseEntity.status(HttpStatus.CREATED).body("Plaga created");
        } catch (Exception e) {
            System.out.println("Error al crear producto");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

    }

    @PostMapping("/listainformes")
    public ResponseEntity<String> createList(
            @RequestBody List<PlagaDto> plagas) {


            plagaService.guardarListaPlagas(plagas);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Plagas creadas correctamente");

        }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody Plaga plaga) {
        System.out.println("Actualizar");
        return plagaRepository.findById(id)
                .map(pla -> {
                    pla.setTipoPlaga(plaga.getTipoPlaga());
                    plagaRepository.save(pla);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        System.out.println("Eliminar");
        if (plagaRepository.existsById(id)) {
            plagaRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
