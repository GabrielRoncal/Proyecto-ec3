package com.gab.ec3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gab.ec3.entity.RecursoDigitalEntity;

@Repository
public interface IRecursoDigitalRepository extends JpaRepository<RecursoDigitalEntity, Long> {
	List<RecursoDigitalEntity> findByEstado(String estado);
	List<RecursoDigitalEntity> findByCategoriaIdCategoria(Long idCategoria);
	List<RecursoDigitalEntity> findByNombreContainingIgnoreCase(String nombre);
        List<RecursoDigitalEntity> findByNombreContainingIgnoreCaseAndEstado(String nombre, String estado);
}