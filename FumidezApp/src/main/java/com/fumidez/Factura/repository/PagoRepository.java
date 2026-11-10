package com.fumidez.Factura.repository;

import com.fumidez.Factura.db.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    /*
     * Todos los pagos registrados para una factura.
     */
    List<Pago> findByFacturaIdOrderByFechaPagoDesc(Integer idFactura);


    /*
     * Total realmente cobrado de una factura.
     *
     * COALESCE evita devolver null cuando todavía
     * no existen pagos.
     */
    @Query("""
            SELECT COALESCE(SUM(p.monto), 0)
            FROM Pago p
            WHERE p.factura.id = :idFactura
            """)
    BigDecimal obtenerTotalCobrado(
            @Param("idFactura") Integer idFactura
    );


    /*
     * Total de ingresos reales recibidos
     * dentro de un período.
     *
     * Después lo utilizaremos para el dashboard:
     *
     * COBRADO DEL MES
     * COBRADO DEL AÑO
     * etc.
     */
    @Query("""
            SELECT COALESCE(SUM(p.monto), 0)
            FROM Pago p
            WHERE p.fechaPago >= :desde
              AND p.fechaPago < :hasta
            """)
    BigDecimal obtenerTotalCobradoPeriodo(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );


    /*
     * Permite saber si una factura ya tiene
     * movimientos financieros asociados.
     *
     * Será importante para evitar ciertas
     * operaciones peligrosas posteriormente.
     */
    boolean existsByFacturaId(Integer idFactura);
}