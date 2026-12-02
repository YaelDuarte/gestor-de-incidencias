package com.gestor.incidencias.dto;

import jakarta.validation.constraints.NotBlank;

public class ActualizarEstadoRequest {

	@NotBlank(message = "El estado es obligatorio, no puede ser nulo o vacio")
	private String estado;
	
	public void setEstado (String estado) {
		this.estado = estado;
	}
	
	public String getEstado () {
		return estado;
	}
}
