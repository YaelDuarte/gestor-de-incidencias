package com.gestor.incidencias.entitys;

import java.time.LocalDateTime;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;



@Entity
public class Incidencia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String titulo;
	
	@Enumerated(EnumType.STRING)
	private Estado estado;
	
	@ManyToOne
	private Tipo tipo;
	
	private String descripcion;
	private LocalDateTime fechaCreacion;

	// Agregamos atributos para saber si esta eliminada o no
	private boolean estaEliminada = false;
	
	public boolean isEstaEliminada() {
		return estaEliminada;
	}

	public void setEstaEliminada(boolean estaEliminada) {
		this.estaEliminada = estaEliminada;
	}

	// CONSTRUCTOR VACIO PARA GENERAR EL OBJETO
	public Incidencia() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setEstado(Estado estado) {
		this.estado = estado;
	}

	public Tipo getTipo() {
		return tipo;
	}

	public void setTipo(Tipo tipo) {
		this.tipo = tipo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}
	
	
	
}
