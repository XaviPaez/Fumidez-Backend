package com.fumidez.Factura.repository;

import com.fumidez.Factura.db.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    Optional<Factura> findByIdOrden(Integer idOrden);

    @Query("""
            SELECT COALESCE(SUM(f.totalFactura), 0)
            FROM Factura f
            WHERE f.fechaEmision >= :desde
              AND f.fechaEmision < :hasta
              AND (
                    f.estadoFactura IS NULL
                    OR UPPER(f.estadoFactura) <> 'ANULADA'
                  )
            """)
    BigDecimal obtenerTotalFacturadoPeriodo(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    @Query("""
            SELECT COALESCE(SUM(f.totalFactura), 0)
            FROM Factura f
            WHERE (
                    f.estadoFactura IS NULL
                    OR UPPER(f.estadoFactura) <> 'ANULADA'
                  )
            """)
    BigDecimal obtenerTotalFacturadoActivo();
}