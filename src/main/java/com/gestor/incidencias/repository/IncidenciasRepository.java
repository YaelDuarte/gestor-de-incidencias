package com.gestor.incidencias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.gestor.incidencias.entitys.Incidencia;
import com.gestor.incidencias.entitys.Estado;
import java.util.List;


public interface IncidenciasRepository extends JpaRepository<Incidencia, Long>,JpaSpecificationExecutor<Incidencia>{

	List<Incidencia> findByEstado(Estado estado);
}
