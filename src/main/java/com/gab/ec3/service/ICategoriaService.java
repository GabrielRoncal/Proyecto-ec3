package com.gab.ec3.service;

import java.util.List;
import java.util.Optional;

import com.gab.ec3.entity.CategoriaEntity;

public interface ICategoriaService {
	List<CategoriaEntity> listarTodos();
	List<CategoriaEntity> listarPorEstado(String estado);
	List<CategoriaEntity> buscarPorFiltros(String nombre, String estado);
	CategoriaEntity guardar(CategoriaEntity categoria);
	Optional<CategoriaEntity> buscarPorId(Long id);
	void eliminarLogico(Long id);
}