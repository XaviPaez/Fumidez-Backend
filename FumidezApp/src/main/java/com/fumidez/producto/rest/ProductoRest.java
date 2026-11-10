package com.fumidez.producto.rest;
import com.fumidez.producto.enums.UnidadMedida;
import com.fumidez.producto.db.Producto;
import com.fumidez.producto.db.Proveedor;
import com.fumidez.producto.dto.ProductoDto;
import com.fumidez.producto.dto.ProveedorDto;
import com.fumidez.producto.repository.ProductoRepository;
import com.fumidez.producto.repository.ProveedorRepository;
import com.fumidez.producto.service.ProductoService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/producto")
@ApplicationScope
public class ProductoRest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProveedorRepository proveedorRestClient;
    @Autowired
    private ProductoService productoService;

    @PostMapping("/descontar")
    public ResponseEntity<?> descontarStock(
            @RequestBody ProductoDto productoDto) {

        System.out.println(productoDto);

        productoService.descontarStock(
                productoDto.getId(),
                productoDto.getCantidad()
        );

        return ResponseEntity.ok("OK");
    }

    @PostMapping("/devolver")
    public ResponseEntity<?> devolverStock(
            @RequestBody ProductoDto productoDto) {

        try {

            productoService.devolverStock(
                    productoDto.getId(),
                    productoDto.getCantidad()
            );

            return ResponseEntity.ok("Stock devuelto correctamente");

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }

    }

    @GetMapping("/unidades-medida")
    public UnidadMedida[] obtenerUnidadesMedida() {
        return UnidadMedida.values();
    }

    @GetMapping("/proveedor/{idProveedor}")
    public List<Producto> findByProveedor(@PathVariable Integer idProveedor) {
        System.out.println("Buscar productos por idProveedor");
        return productoRepository.findByIdProveedor(idProveedor);

    }

    @GetMapping("/proveedor")
    public List<ProductoDto> findAllWithProveedor() {
        System.out.println("Buscar todos");

        List<Producto> productos = productoRepository.findAll();

        return productos.stream()
                .map(producto -> {
                    ProductoDto dto = new ProductoDto();
                    dto.setId(producto.getId());
                    dto.setUnidadMedida(producto.getUnidadMedida());
                    dto.setCantidad(producto.getCantidad());
                    dto.setPrecio(producto.getPrecio());
                    dto.setNombre(producto.getNombre());
                    Proveedor proveedor = proveedorRestClient.findById(producto.getIdProveedor()).get();
                    ProveedorDto proveedorDto = new ProveedorDto();
                    proveedorDto.setId(proveedor.getId());
                    proveedorDto.setDireccion(proveedor.getDireccion());
                    proveedorDto.setN_cuenta(proveedor.getN_cuenta());
                    proveedorDto.setNombre(proveedor.getNombre());
                    dto.setProveedor(proveedorDto);
                    return dto;
                })
                .toList();

    }

    @GetMapping
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> findById(@PathVariable Integer id) {
        System.out.println("Buscar por id");
        Optional<Producto> producto = productoRepository.findById(id);
        return producto.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody Producto producto) {
        System.out.println("Crear");
        try {
            Optional<Proveedor> proveedorDto = proveedorRestClient.findById(producto.getIdProveedor());
            productoRepository.save(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body("Producto created");
        } catch (Exception e) {
            System.out.println("Error al crear producto");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody Producto producto) {
        System.out.println("Actualizar");
        return productoRepository.findById(id)
                .map(pro -> {
                    pro.setNombre(producto.getNombre());
                    pro.setCantidad(producto.getCantidad());
                    pro.setUnidadMedida(producto.getUnidadMedida());
                    pro.setPrecio(producto.getPrecio());
                    pro.setIdProveedor(producto.getIdProveedor());
                    productoRepository.save(pro);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
