package com.fumidez.Desratizacion.repository;

import com.fumidez.Desratizacion.db.FormularioIPM;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormularioRepository extends JpaRepository<FormularioIPM, Integer> {

   List<FormularioIPM >  findByInformeId(Integer informeId );


}
