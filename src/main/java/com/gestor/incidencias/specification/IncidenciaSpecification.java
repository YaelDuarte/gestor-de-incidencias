package com.gestor.incidencias.specification;

import org.springframework.data.jpa.domain.Specification;

import com.gestor.incidencias.entitys.Estado;
import com.gestor.incidencias.entitys.Incidencia;
import com.gestor.incidencias.exception.EstadoInvalidoException;

public class IncidenciaSpecification {

	public static Specification<Incidencia> contieneTitulo(String titulo){
		return (root,query,cb) -> {
			if(titulo.trim() == null || titulo.isBlank()) {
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
	
}
