package com.gestor.incidencias.specification;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.gestor.incidencias.entitys.Estado;
import com.gestor.incidencias.entitys.Incidencia;
import com.gestor.incidencias.exception.EstadoInvalidoException;

public class IncidenciaSpecification {

	public static Specification<Incidencia> contieneTitulo(String titulo){
		return (root,query,cb) -> {
			if(titulo == null || titulo.isBlank()) {
				return null;
			}
			
			return cb.like(cb.lower(root.get("titulo")), "%" + titulo.toLowerCase().trim() + "%");
		};
	}
	
	
	public static Specification<Incidencia> contieneEstado(String estado){
		
		return(root,query,cb) -> {
			if(estado == null || estado.isBlank()) {
				return null;
			}
			
			
			try {
				Estado estadoBuscado = Estado.valueOf(estado.toUpperCase());
				return cb.equal(root.get("estado"), estadoBuscado);
			}catch(IllegalArgumentException e) {
				throw new EstadoInvalidoException("Estado inexistente,favor de valida");
			}
			

		};
	}
	
	
	// Metodo estatico para la busqueda por tipo, usando el Specification y el cb (Critearial Builder)
	public static Specification<Incidencia> contieneTipo(Long tipoId){
		
		return(root,query,cb) ->{
			
			if(tipoId == null) {
				return null;
			}
			
			return cb.equal(root.get("tipo").get("id"), tipoId);
		};
	}
	
	// Metodo estatico para la busqueda por rango de fechas
	@SuppressWarnings("unused")
	public static Specification<Incidencia> rangoFechas(LocalDateTime fechaInicio, LocalDateTime fechaFinal){
		
		return(root,query,cb) ->{
			
			if(fechaInicio == null && fechaFinal == null) {
				return null;
			}else if(fechaFinal == null) {
				//  Filtrar desde un límite inferior, en este caso desde la fecha de incio
				return cb.greaterThanOrEqualTo(root.get("fechaCreacion"), fechaInicio);
			}else if(fechaInicio == null) {
				// Filtrar hasta un límite superior, es decir la fecha final es el limite
				return cb.lessThanOrEqualTo(root.get("fechaCreacion"), fechaFinal);
			}
			
			// Filtrar entre una fecha inferior y superior, la fecha inicio y fin.
			return cb.between(root.get("fechaCreacion"), fechaInicio, fechaFinal);
		};
	}
	
	// Metodo para crear la busqueda dinamica para los filtros
	public static Specification<Incidencia> consultaDinamica(String titulo, String estado,Long tipoId, LocalDateTime fechaInicio,
			LocalDateTime fechaFinal){
		
		return noEliminadas().and(contieneTitulo(titulo)).and(contieneEstado(estado))
				.and(contieneTipo(tipoId)).and(rangoFechas(fechaInicio, fechaFinal));
	}
	
	
	// Metodo para filtrar las incidencias no eliminadas logicamente
	public static Specification<Incidencia> noEliminadas(){
		return(root,query,cb) ->
			cb.isFalse(root.get("estaEliminada"));
		
	}
	
	// Metodo que combina specification con la busqueda por estado
	public static Specification<Incidencia> busquedaPorEstado(String estado){
		return noEliminadas().and(contieneEstado(estado));
	}
	
	// Metodo usando Specfication para la busqueda mediante le id
	public static Specification<Incidencia> busquedaPorId(Long id){
		return (root,query,cb) ->{
			return cb.equal(root.get("id"), id);
		};
	}
	
	// Metodo para consultar las incidencias que UNICAMENTE han sido ELIMINADAS
	public static Specification<Incidencia> soloEliminada(){
		return(root,query,cb) ->
			cb.isTrue(root.get("estaEliminada"));
	}
}
