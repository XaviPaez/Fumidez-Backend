package com.fumidez.Fumidez.repository;

import com.fumidez.Fumidez.db.SucursalCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SucursalClienteRepository
        extends JpaRepository<SucursalCliente, Integer> {

    List<SucursalCliente> findByClienteId(Integer clienteId);

    List<SucursalCliente> findByClienteIdAndActivaTrue(Integer clienteId);
}