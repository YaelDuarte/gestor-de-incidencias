package com.gestor.incidencias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.gestor.incidencias.entitys.Incidencia;
import com.gestor.incidencias.dto.EstadisticaEstadoResponse;
import com.gestor.incidencias.entitys.Estado;
import java.util.List;


public interface IncidenciasRepository extends JpaRepository<Incidencia, Long>,JpaSpecificationExecutor<Incidencia>{

	List<Incidencia> findByEstado(Estado estado);
	
	/*
	 * Creamos el query para JPQL, usando el objecto incidencia que para el query se llamara i
	 * y como vemos se invoca con el SELECT new y obligatoriamente poniendo el package donde esta 
	 * el DTO
	 */
	@Query("""
		    SELECT new com.gestor.incidencias.dto.EstadisticaEstadoResponse(
		        i.estado,
		        COUNT(i)
		    )
		    FROM Incidencia i
		    WHERE i.estaEliminada = false
		    GROUP BY i.estado
		""")
	List<EstadisticaEstadoResponse> listarEstadisticas();
}
