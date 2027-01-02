package com.gestor.incidencias.controller;




import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gestor.incidencias.dto.ActualizarEstadoRequest;
import com.gestor.incidencias.dto.ActualizarIncidenciaRequest;
import com.gestor.incidencias.dto.EstadisticaEstadoResponse;
import com.gestor.incidencias.dto.IncidenciaRequest;
import com.gestor.incidencias.dto.IncidenciaResponse;
import com.gestor.incidencias.exception.GlobalExceptionHandler;
import com.gestor.incidencias.service.IncidenciaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/incidencias")
public class IncidenciaController {

    private final GlobalExceptionHandler globalExceptionHandler;

	// Hacemos la inyeccion del servicio mediante constructor
	private final IncidenciaService incidenciaS;
	public IncidenciaController (IncidenciaService incidenciaS, GlobalExceptionHandler globalExceptionHandler) {
		this.incidenciaS = incidenciaS;
		this.globalExceptionHandler = globalExceptionHandler;
	}
	
	
	@PostMapping
	public ResponseEntity<IncidenciaResponse> guardarIncidencia(@Valid @RequestBody IncidenciaRequest incidencia){
		IncidenciaResponse incidenciaNueva = incidenciaS.guardarIncidencia(incidencia);
		return new ResponseEntity<>(incidenciaNueva,HttpStatus.CREATED);
	}
	
	@GetMapping
	public ResponseEntity<List<IncidenciaResponse>> listaIncidencias(){
		List<IncidenciaResponse> listaIncidencias = incidenciaS.findAll();
		return new ResponseEntity<>(listaIncidencias,HttpStatus.OK);		
	}
	
	// Busqueda centralizada por id unico de la incidencia 
	@GetMapping("/{id}")
	public IncidenciaResponse buscarIncidenciaPorId(@PathVariable Long id) {
		return incidenciaS.findById(id);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<IncidenciaResponse> modificarIncidencia(@PathVariable Long id,
			@Valid @RequestBody ActualizarIncidenciaRequest incidencia){
		IncidenciaResponse incidenciaModificada = incidenciaS.editarIncidencia(id, incidencia);
		return new ResponseEntity<IncidenciaResponse>(incidenciaModificada,HttpStatus.OK);
	} 
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarIncidencia(@PathVariable Long id){
		incidenciaS.eliminarIncidenciaPorId(id);
		return ResponseEntity.noContent().build();
	}
	
	//Obtenemos las incidencias por estado
	@GetMapping("/estado/{estado}")
	public ResponseEntity<List<IncidenciaResponse>> listarIncidenciasPorEstado(@PathVariable String estado){
		List<IncidenciaResponse> listaIncidencias = incidenciaS.buscarPorEstado(estado);
		return new ResponseEntity<>(listaIncidencias,HttpStatus.OK);
	}
	
	// Modificamos unicamente el estado de la incidencia
	@PatchMapping("/estado/{id}")
	public ResponseEntity<IncidenciaResponse> modificarEstadoDeIncidencia(@PathVariable Long id, 
			@Valid @RequestBody ActualizarEstadoRequest actualizarEstado){
		IncidenciaResponse incidenciaRespuesta = incidenciaS.modificarEstadoIncidencia(actualizarEstado, id);
		return new ResponseEntity<>(incidenciaRespuesta,HttpStatus.OK);
	}
	
	// Obtenemos la lista mediante la paginacion
	@GetMapping("/paginadas")
	public ResponseEntity<Page<IncidenciaResponse>> listarIncidenciasPaginas(
			@PageableDefault(page = 0, size = 5) Pageable paginacion ){
		Page<IncidenciaResponse> listaIncidencias = incidenciaS.listarIncidenciasPaginadas(paginacion);
		return new ResponseEntity<Page<IncidenciaResponse>>(listaIncidencias,HttpStatus.OK);
	}
	
	// Endpoint que recibe los parametros de busqueda para que sean por filtros
	@GetMapping("/filtrosPaginados")
	public ResponseEntity<Page<IncidenciaResponse>> busquedaPorFiltros(@RequestParam(required = false) String titulo,
			@RequestParam(required = false) String estado,@RequestParam(required = false) Long tipoId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFinal,
			@PageableDefault(page = 0, size = 5) Pageable paginacion){
		
		Page<IncidenciaResponse> listaBusquedaPorFiltros = incidenciaS.busquedaPorFiltros(titulo, estado, tipoId, 
				fechaInicio, fechaFinal, paginacion);
		
		return new ResponseEntity<Page<IncidenciaResponse>> (listaBusquedaPorFiltros,HttpStatus.OK);
	}
	
	// Endpoint para la recuperacion de alguna incidencia eliminada
	@PatchMapping("/{id}/restaurar")
	public ResponseEntity<IncidenciaResponse> recuperarIncidencia(@PathVariable Long id){
		IncidenciaResponse recuperarIncidencia = incidenciaS.restaurarIncidencia(id);
		return new ResponseEntity<>(recuperarIncidencia,HttpStatus.OK);
	}
	
	// Endpoint para retornar las estadisticas de las incidencias por estado
	@GetMapping("/estadisticas/estados")
	public ResponseEntity<List<EstadisticaEstadoResponse>> estadisticasPorEstado(){
		List<EstadisticaEstadoResponse> listaDeEstadisticas = incidenciaS.estadisticasPorEstado();
		return new ResponseEntity<>(listaDeEstadisticas , HttpStatus.OK);
	}
	
	// Creamos un edpoint para poder visualizar y traer las incidencias eliminadas
	@GetMapping("/visualizar/eliminadas")
	public ResponseEntity<Page<IncidenciaResponse>> listarIncidenciasEliminadas(@PageableDefault(page = 0, size = 5) Pageable paginacion){
		Page<IncidenciaResponse> listaIncidenciasEliminadas = incidenciaS.listarInicdenciasEliminadas(paginacion);
		return new ResponseEntity<>(listaIncidenciasEliminadas,HttpStatus.OK);
	}
}
