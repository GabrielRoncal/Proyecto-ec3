package com.gab.ec3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gab.ec3.entity.CategoriaEntity;

public interface ICategoriaRepository extends JpaRepository<CategoriaEntity, Long>
{
	List<CategoriaEntity> findByEstado(String estado);
	List<CategoriaEntity> findByNombreContainingIgnoreCase(String nombre);
	List<CategoriaEntity> findByNombreContainingIgnoreCaseAndEstado(String nombre, String estado);
}