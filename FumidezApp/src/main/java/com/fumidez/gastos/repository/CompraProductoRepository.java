package com.fumidez.gastos.repository;

import com.fumidez.gastos.db.CompraProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CompraProductoRepository
        extends JpaRepository<CompraProducto, Integer> {

    List<CompraProducto> findByFechaBetweenOrderByFechaDesc(
            LocalDateTime desde,
            LocalDateTime hasta
    );

    List<CompraProducto> findByIdProductoOrderByFechaDesc(
            Integer idProducto
    );
}