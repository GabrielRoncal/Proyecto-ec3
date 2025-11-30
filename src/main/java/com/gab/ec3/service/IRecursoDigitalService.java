package com.gab.ec3.service;

import java.util.List;
import java.util.Optional;

import com.gab.ec3.entity.RecursoDigitalEntity;

public interface IRecursoDigitalService {
	
	RecursoDigitalEntity guardar(RecursoDigitalEntity recurso);
	Optional<RecursoDigitalEntity> buscarPorId(Long id);
	List<RecursoDigitalEntity> listarTodos();
	List<RecursoDigitalEntity> listarPorEstado(String estado);
	List<RecursoDigitalEntity> listarPorCategoria(Long idCategoria);
	List<RecursoDigitalEntity> buscarPorTitulo(String nombre);
	List<RecursoDigitalEntity> buscarPorFiltrosCombinados(String nombre, String estado); 
	void eliminar(Long id);
	void eliminarLogico(Long id);
}