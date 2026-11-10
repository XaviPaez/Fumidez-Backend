package com.fumidez.producto.rest;


import com.fumidez.producto.db.Producto;
import com.fumidez.producto.db.Proveedor;
import com.fumidez.producto.dto.ProductoDto;
import com.fumidez.producto.dto.ProveedorDto;
import com.fumidez.producto.repository.ProductoRepository;
import com.fumidez.producto.repository.ProveedorRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/proveedor")
@Transactional
@ApplicationScope
public class ProveedorRest {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private ProductoRepository productoRestClient;

    @GetMapping
    public List<ProveedorDto> findAll() {
        System.out.println("Buscar todos");

        return proveedorRepository.findAll()
                .stream()
                .map(prov -> {
                    ProveedorDto dto = new ProveedorDto();
                    dto.setId(prov.getId());
                    dto.setNombre(prov.getNombre());
                    dto.setDireccion(prov.getDireccion());
                    dto.setN_cuenta(prov.getN_cuenta());
                    return dto;
                })
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorDto> findById(@PathVariable Integer id) {
        System.out.println("Buscar por id");

        Optional<Proveedor> proveedorOpt = proveedorRepository.findById(id);

        if (proveedorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Proveedor proveedor = proveedorOpt.get();

        ProveedorDto dto = new ProveedorDto();
        dto.setId(proveedor.getId());
        dto.setNombre(proveedor.getNombre());
        dto.setDireccion(proveedor.getDireccion());
        dto.setN_cuenta(proveedor.getN_cuenta());

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProveedorDto> findByIdProductos(@PathVariable Integer id) {
        Optional<Proveedor> proveedorOpt = proveedorRepository.findById(id);
        if (proveedorOpt.isPresent()) {
            Proveedor proveedor = proveedorOpt.get();
            List<Producto> productos = productoRestClient.findByIdProveedor(id);
            ProveedorDto proveedorDto = new ProveedorDto();
            proveedorDto.setId(proveedor.getId());
            proveedorDto.setNombre(proveedor.getNombre());
            proveedorDto.setDireccion(proveedor.getDireccion());
            proveedorDto.setN_cuenta(proveedor.getN_cuenta());
            List<ProductoDto> productosDto = productos.stream().map(producto -> {

                ProductoDto dto = new ProductoDto();
                dto.setId(producto.getId());
                dto.setNombre(producto.getNombre());
                dto.setCantidad(producto.getCantidad());
                dto.setPrecio(producto.getPrecio());
                return dto;
            }).toList();
            proveedorDto.setProductos(productosDto);
            return ResponseEntity.ok(proveedorDto);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/productos")
    public List<ProveedorDto> findByIdProductosTodos() {

        System.out.println("Buscar todos");

        List<Proveedor> preveedores = proveedorRepository.findAll();

        return preveedores.stream()
                .map(prov -> {

                    List<Producto> productos = productoRestClient.findByIdProveedor(prov.getId());

                    ProveedorDto proveedorDto = new ProveedorDto();
                    proveedorDto.setId(prov.getId());
                    proveedorDto.setNombre(prov.getNombre());
                    proveedorDto.setDireccion(prov.getDireccion());
                    proveedorDto.setN_cuenta(prov.getN_cuenta());
                    List<ProductoDto> productosDto = productos.stream().map(producto -> {

                        ProductoDto dto = new ProductoDto();
                        dto.setId(producto.getId());
                        dto.setNombre(producto.getNombre());
                        dto.setCantidad(producto.getCantidad());
                        dto.setPrecio(producto.getPrecio());
                        return dto;
                    }).toList();
                    proveedorDto.setProductos(productosDto);

                    return proveedorDto;
                })
                .toList();
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody Proveedor proveedor) {
        System.out.println("Crear");
        proveedorRepository.save(proveedor);
        return ResponseEntity.status(HttpStatus.CREATED).body("proveedor created");
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody Proveedor proveedor) {
        System.out.println("Actualizar");
        return proveedorRepository.findById(id)
                .map(pro -> {
                    pro.setNombre(proveedor.getNombre());
                    pro.setDireccion(proveedor.getDireccion());
                    pro.setN_cuenta(proveedor.getN_cuenta());
                    proveedorRepository.save(pro);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        System.out.println("Eliminar");
        if (proveedorRepository.existsById(id)) {
            proveedorRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
