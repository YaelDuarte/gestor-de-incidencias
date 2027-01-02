package com.gestor.incidencias.dto;

import com.gestor.incidencias.entitys.Estado;

public class EstadisticaEstadoResponse {

	// Creamos un DTO para las estadisticas de la cantidad de incidencias.
	private Estado estado;
	private Long cantidadDeIncidencias;
	
	// El contructor es necesario para la construccion con el QUERY
	public EstadisticaEstadoResponse(Estado estado, Long cantidadDeIncidencias) {
		this.cantidadDeIncidencias = cantidadDeIncidencias;
		this.estado = estado;
	}
	
	public Estado getEstado() {
		return estado;
	}
	public void setEstado(Estado estado) {
		this.estado = estado;
	}
	public Long getCantidadDeIncidencias() {
		return cantidadDeIncidencias;
	}
	public void setCantidadDeIncidencias(Long cantidadDeIncidencias) {
		this.cantidadDeIncidencias = cantidadDeIncidencias;
	}
	
	
}
