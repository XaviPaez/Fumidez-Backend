package com.fumidez.plaga.repository;

import com.fumidez.plaga.db.Plaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlagaRepository  extends JpaRepository<Plaga, Integer> {
    public List<Plaga> findByInformeId(Integer informeId );
}
