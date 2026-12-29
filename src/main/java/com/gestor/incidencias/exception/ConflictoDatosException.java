package com.gestor.incidencias.exception;

public class ConflictoDatosException extends RuntimeException{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public ConflictoDatosException(String mensaje) {
		super(mensaje);
	}
}
