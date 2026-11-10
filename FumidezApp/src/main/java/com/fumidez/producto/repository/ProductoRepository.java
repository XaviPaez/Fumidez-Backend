package com.fumidez.producto.repository;

import com.fumidez.producto.db.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository  extends JpaRepository<Producto, Integer> {
    List<Producto> findByIdProveedor(Integer idProveedor);
}
