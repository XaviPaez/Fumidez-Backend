package com.fumidez.informe.repository;

import com.fumidez.informe.db.InformeIpm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

public interface InformeIpmRepository extends JpaRepository<InformeIpm, Integer> {

    Optional<InformeIpm> findByIdOrden(Integer idOrden);
    @Query("""
        SELECT COALESCE(SUM(i.precio), 0)
        FROM InformeIpm i, OrdenTrabajo o
        WHERE i.idOrden = o.id
          AND o.fecha >= :desde
          AND o.fecha < :hasta
        """)
    BigDecimal obtenerTotalEjecutadoPeriodo(
            @Param("desde") Date desde,
            @Param("hasta") Date hasta
    );
}