package com.distribuida.almacenamiento.repository;

import com.distribuida.almacenamiento.db.Foto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FotoRepository extends JpaRepository<Foto, Integer> {

    List<Foto> findByIdInforme(Integer idInforme);

}