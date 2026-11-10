package com.fumidez.Fumidez.repository;

import com.fumidez.Fumidez.db.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
}
