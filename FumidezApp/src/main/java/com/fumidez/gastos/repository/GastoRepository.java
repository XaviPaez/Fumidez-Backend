package com.fumidez.gastos.repository;

import com.fumidez.gastos.db.Gasto;
import com.fumidez.gastos.enums.CategoriaGasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GastoRepository
        extends JpaRepository<Gasto, Integer> {

    List<Gasto> findByFechaBetweenOrderByFechaDesc(
            LocalDateTime desde,
            LocalDateTime hasta
    );

    List<Gasto> findByIdOrdenOrderByFechaDesc(
            Integer idOrden
    );

    List<Gasto> findByCategoriaAndFechaBetweenOrderByFechaDesc(
            CategoriaGasto categoria,
            LocalDateTime desde,
            LocalDateTime hasta
    );
}