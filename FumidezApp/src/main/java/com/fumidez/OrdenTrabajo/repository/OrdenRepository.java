package com.fumidez.OrdenTrabajo.repository;

import com.fumidez.OrdenTrabajo.db.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenRepository extends JpaRepository<OrdenTrabajo, Integer> {

    List<OrdenTrabajo> findByIdUsuarios(Integer idUsuarios);
    List<OrdenTrabajo> findByIdClientes(Integer idClientes);
    Optional<OrdenTrabajo> findById(Integer idOrden);

    // Máximo número de orden numérico existente.
    // La columna es String, así que solo se consideran valores
    // compuestos exclusivamente por dígitos; los valores
    // antiguos no numéricos ingresados a mano se ignoran.
    @Query(
        value = "SELECT MAX(CAST(numero_orden AS INTEGER)) " +
                "FROM orden_trabajo " +
                "WHERE numero_orden ~ '^[0-9]+$'",
        nativeQuery = true
    )
    Integer findMaxNumeroOrdenNumerico();

}
