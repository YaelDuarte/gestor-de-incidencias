package com.gestor.incidencias.service;

import java.time.LocalDateTime;
import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestor.incidencias.dto.ActualizarEstadoRequest;
import com.gestor.incidencias.dto.ActualizarIncidenciaRequest;
import com.gestor.incidencias.dto.EstadisticaEstadoResponse;
import com.gestor.incidencias.dto.IncidenciaRequest;
import com.gestor.incidencias.dto.IncidenciaResponse;
import com.gestor.incidencias.entitys.Estado;
import com.gestor.incidencias.entitys.Incidencia;
import com.gestor.incidencias.entitys.Tipo;
import com.gestor.incidencias.exception.ConflictoDatosException;
import com.gestor.incidencias.exception.EstadoInvalidoException;
import com.gestor.incidencias.exception.TransicionEstadoInvalidaException;
import com.gestor.incidencias.mapper.IncidenciaMapper;
import com.gestor.incidencias.repository.IncidenciasRepository;
import com.gestor.incidencias.repository.TiposRepositorys;
import com.gestor.incidencias.specification.IncidenciaSpecification;

import jakarta.persistence.EntityNotFoundException;


@Service
public class IncidenciaService {


	private final IncidenciasRepository incidenciaRepo;
	private final TiposRepositorys tipoRepo;
	private final IncidenciaMapper incidenciaMap;
	
	public IncidenciaService(IncidenciasRepository incidenciaRepo, TiposRepositorys tipoRepo,IncidenciaMapper incidenciaMap) {
		this.incidenciaRepo = incidenciaRepo;
		this.tipoRepo = tipoRepo;
		this.incidenciaMap = incidenciaMap;
	}
	
	@Transactional
	public IncidenciaResponse guardarIncidencia(IncidenciaRequest incidencia) throws  EntityNotFoundException{
		Incidencia conversionDto =incidenciaMap.toEntity(incidencia);
		LocalDateTime fechaActual = LocalDateTime.now();
		// Busqueda del tipo para la asignacion 
		Tipo tipo = tipoRepo.findById(incidencia.getTipoId()).orElseThrow( () -> 
		new EntityNotFoundException("Valor no encontrado"));
		
		conversionDto.setFechaCreacion(fechaActual);
		conversionDto.setEstado(Estado.PENDIENTE);
		conversionDto.setTipo(tipo);
		
		Incidencia response = incidenciaRepo.save(conversionDto);
		return incidenciaMap.toResponse(response);
	}
	
	@Transactional(readOnly = true)
	public IncidenciaResponse findById(Long id) {
		return incidenciaMap.toResponse(buscarIncidenciaPorId(id));
	}
	
	
	// Listamos todas las incidencias que se han creado hasta la fecha
	@Transactional(readOnly = true)
	public List<IncidenciaResponse> findAll(){
		return incidenciaRepo.findAll(IncidenciaSpecification.noEliminadas()).stream().map(incidenciaMap::toResponse).toList();
		//return incidenciaRepo.findAll().stream().map(incidenciaMap::toResponse).toList(); 
	}
	
	// Buscamos la incidenci a actualizar y posterior actualizamos y devolvemos esa misma incidencia
	@Transactional
	public IncidenciaResponse editarIncidencia(Long id, ActualizarIncidenciaRequest incidenciaRequest) {
		Incidencia incidencia = buscarIncidenciaPorId(id);
		incidencia = incidenciaMap.toEditarEntity(incidenciaRequest, incidencia);
		Tipo tipo = tipoRepo.findById(incidenciaRequest.getTipoId()).orElseThrow( () -> new EntityNotFoundException());
		incidencia.setTipo(tipo);
		return incidenciaMap.toResponse(incidencia);
		
	}
	
	// Implementacion del servicio para eliminar un registro, mediante un ID
	@Transactional
	public void eliminarIncidenciaPorId(Long id) {
		Incidencia incidencia = buscarIncidenciaPorId(id);
			incidencia.setEstaEliminada(true);
	}
	
	
	private Incidencia buscarIncidenciaPorId(Long id) {
		Specification<Incidencia> specific = Specification.where(IncidenciaSpecification.noEliminadas())
				.and(IncidenciaSpecification.busquedaPorId(id));
		
		//return incidenciaRepo.findById(id).orElseThrow( () -> new EntityNotFoundException()); 
		return incidenciaRepo.findOne(specific).orElseThrow( () -> new EntityNotFoundException());
	}
	
	@Transactional(readOnly = true)
	// Metodo para buscar incidencia por estado
	public List<IncidenciaResponse> buscarPorEstado(String estado) {
		List<Incidencia> incidenciasPorEstado = incidenciaRepo.findAll(IncidenciaSpecification.busquedaPorEstado(estado));
		//List<Incidencia> incidenciaPorEstado = incidenciaRepo.findByEstado(estadoABuscar);
		return incidenciasPorEstado.stream().map(incidenciaMap::toResponse).toList();
	}
	
	@Transactional
	public IncidenciaResponse modificarEstadoIncidencia(ActualizarEstadoRequest estado,Long id){
		Incidencia incidenciaBuscada = buscarIncidenciaPorId(id);
		Estado estadoNuevo = conversionEstado(estado.getEstado());
		boolean trancision = transicionPermitida(incidenciaBuscada.getEstado(), estadoNuevo);
		
		if(!trancision) {
			throw new TransicionEstadoInvalidaException("Transicion de estado Invalido");
		}else {
			incidenciaMap.toEditarEstadoEntity(estadoNuevo, incidenciaBuscada);
		}
		
		return incidenciaMap.toResponse(incidenciaBuscada);
	}
	
	
	// Listamos las incidencias de manera paginada
	public Page<IncidenciaResponse> listarIncidenciasPaginadas(Pageable pageable){
		Page<Incidencia> listaIncidencias = incidenciaRepo.findAll(IncidenciaSpecification.noEliminadas(),pageable);
		//Page<IncidenciaResponse> listaConvertida = listaIncidencias.map(incidenciaMap::toResponse);
		return listaIncidencias.map(incidenciaMap::toResponse);
	}
	
	
	// Realizamos las validaciones de lo que se mande por filtro para construir el query y retornar las incidencias encontradas
	@Transactional(readOnly = true)
	public Page<IncidenciaResponse> busquedaPorFiltros(String titulo, String estado,Long tipoId,LocalDateTime fechaInicio,
		    LocalDateTime fechaFinal,Pageable pageable){
		
		// Validamos el rango de fechas
		if(fechaInicio != null && fechaFinal != null && fechaInicio.isAfter(fechaFinal)) {
			throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
		}
		
		// Validamos que el tipo exista
		if(tipoId != null) {
			if(!tipoRepo.existsById(tipoId)) {
				throw new EntityNotFoundException();
			}
		}
		
		// Creamos el Page para que nos retorne una lista con las incidencias encontradas
		Page<Incidencia> listaIncidenciasFiltros = incidenciaRepo.findAll(IncidenciaSpecification.consultaDinamica
				(titulo, estado, tipoId, fechaInicio, fechaFinal), pageable);
		
		// Regresamos una "lista" paginada pero de incidenciaResponse
		return listaIncidenciasFiltros.map(incidenciaMap::toResponse);
	}
	
	// Funcion para poder recuperar una incidencia ELIMINADA logicamente 
	@Transactional
	public IncidenciaResponse restaurarIncidencia(Long id) {
		
		Incidencia incidenciaEncontrada = buscarPorIdSinFiltro(id);
		
		if(incidenciaEncontrada.isEstaEliminada()) {
			incidenciaEncontrada.setEstaEliminada(false);
		}else {
			throw new ConflictoDatosException("La incidencia no se encuentra eliminada");
		}
		
		return incidenciaMap.toResponse(incidenciaEncontrada);
	}
	
	// Metodo para retornar las estadisticas por estado
	@Transactional(readOnly = true)
	public List<EstadisticaEstadoResponse> estadisticasPorEstado(){
		return incidenciaRepo.listarEstadisticas();
	}
	
	// Metodo para traer UNICAMENTE las incidencias ELIMINADAS
	@Transactional(readOnly = true)
	public Page<IncidenciaResponse> listarInicdenciasEliminadas(Pageable pageable){
		// Creamos nuestra lista Page con las incidencias y las traemos con el metodo
		Page<Incidencia> incidenciasEliminadas = incidenciaRepo.findAll(IncidenciaSpecification.soloEliminada(), pageable);
		// Las convertimos al response en el map
		return incidenciasEliminadas.map(incidenciaMap::toResponse);
	}
	
	// SWITCH para revisar que el cambio de estado este permitido
	private boolean transicionPermitida(Estado estadoActual,Estado estadoNuevo) {
		
		switch(estadoActual) {
			case PENDIENTE:
				if (estadoNuevo == Estado.EN_PROCESO) {
                    return true;
                }
                break;
			case EN_PROCESO:
				if (estadoNuevo == Estado.RESUELTO) {
                    return true;
                }
                break;
			case RESUELTO:
				if (estadoNuevo == Estado.CERRADO) {
                    return true;
                }
                break;
			case CERRADO:
				if (estadoNuevo == Estado.PENDIENTE) {
                   return true;
                }
                break;
			default:
				return false;
		}
		return false;
	}
	
	
	// Metodo privado que usamos para convertir el String a un ESTADO del ENUM
	private Estado conversionEstado (String estado) {
		try {
			return Estado.valueOf(estado.toUpperCase());
		}catch(IllegalArgumentException e) {
			throw new EstadoInvalidoException("Trancision de estado NO PERMITIDO");
		}
		
	}
	
	// Metod privado para la busqueda de las incidencias eliminadas y no eliminadas
	private Incidencia buscarPorIdSinFiltro(Long id) {
		// Declaramos nuestro objectos Specification asi como el metodo creado
		Specification<Incidencia> specificInc = IncidenciaSpecification.busquedaPorId(id);
		return incidenciaRepo.findOne(specificInc).orElseThrow( () -> new EntityNotFoundException());
	}
}
