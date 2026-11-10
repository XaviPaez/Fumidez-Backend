package com.fumidez.Desratizacion.repository;

import com.fumidez.Desratizacion.db.PuntoControl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PuntoControlRepository
        extends JpaRepository<PuntoControl, Integer> {

    // Puntos generales del cliente.
    List<PuntoControl>
    findByClienteIdAndSucursalIdIsNullAndActivoTrueOrderByNumeroPuntoAsc(
            Integer clienteId
    );

    // Puntos específicos de una sucursal.
    List<PuntoControl>
    findByClienteIdAndSucursalIdAndActivoTrueOrderByNumeroPuntoAsc(
            Integer clienteId,
            Integer sucursalId
    );

    // Todos los puntos configurados del cliente.
    List<PuntoControl>
    findByClienteIdAndActivoTrueOrderByNumeroPuntoAsc(
            Integer clienteId
    );
}