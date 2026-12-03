package com.gestor.incidencias.exception;

public class TransicionEstadoInvalidaException extends RuntimeException{
	public TransicionEstadoInvalidaException(String mensaje) {
		super(mensaje);
	}
}
