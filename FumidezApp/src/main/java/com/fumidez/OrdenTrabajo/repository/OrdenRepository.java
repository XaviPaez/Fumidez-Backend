package com.fumidez.OrdenTrabajo.repository;

import com.fumidez.OrdenTrabajo.db.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenRepository extends JpaRepository<OrdenTrabajo, Integer> {

    List<OrdenTrabajo> findByIdUsuarios(Integer idUsuarios);
    List<OrdenTrabajo> findByIdClientes(Integer idClientes);
    Optional<OrdenTrabajo> findById(Integer idOrden);

}
