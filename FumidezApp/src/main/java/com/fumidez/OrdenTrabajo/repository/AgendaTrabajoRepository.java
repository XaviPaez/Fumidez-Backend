package com.fumidez.OrdenTrabajo.repository;

import com.fumidez.OrdenTrabajo.db.AgendaTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AgendaTrabajoRepository
        extends JpaRepository<AgendaTrabajo, Integer> {

    List<AgendaTrabajo> findByFecha(LocalDate fecha);

    List<AgendaTrabajo> findByFechaBetween(
            LocalDate desde,
            LocalDate hasta
    );

    List<AgendaTrabajo> findByClienteId(Integer clienteId);

    List<AgendaTrabajo> findByUsuarioId(Integer usuarioId);
}