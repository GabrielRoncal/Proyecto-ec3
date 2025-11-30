package com.gab.ec3.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gab.ec3.entity.RecursoDigitalEntity;
import com.gab.ec3.repository.IRecursoDigitalRepository;
import com.gab.ec3.service.ICategoriaService;
import com.gab.ec3.service.IRecursoDigitalService;
import com.gab.ec3.exception.CategoriaNoEncontradaException;

import jakarta.persistence.EntityNotFoundException; 
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecursoDigitalServiceImpl implements IRecursoDigitalService {

    private final IRecursoDigitalRepository repoRecurso;
    private final ICategoriaService serviceCategoria; 
	
    @Override
    public RecursoDigitalEntity guardar(RecursoDigitalEntity recurso) {
        log.info("S-RD: Intentando guardar/actualizar recurso: {}", recurso.getNombre());
        Long idCategoriaAsociada = recurso.getCategoria() != null ? recurso.getCategoria().getIdCategoria() : null;
        
        if (idCategoriaAsociada == null || serviceCategoria.buscarPorId(idCategoriaAsociada).isEmpty()) {
            throw new CategoriaNoEncontradaException("La categoría asociada no existe o es nula.");
        }
        
        if (recurso.getIdRecurso() == null || recurso.getIdRecurso() == 0) {
            recurso.setEstado("A");
        }	
        return repoRecurso.save(recurso);
    }

    @Override
    public Optional<RecursoDigitalEntity> buscarPorId(Long id) {
        log.info("S-RD: Buscando recurso por ID: {}", id);
        return repoRecurso.findById(id);
    }

    @Override
    public List<RecursoDigitalEntity> listarTodos() {
        log.info("S-RD: Listando todos los recursos");
        return repoRecurso.findAll();
    }

    @Override
    public List<RecursoDigitalEntity> listarPorEstado(String estado) {
        log.info("S-RD: Filtrando recursos por estado: {}", estado);
        return repoRecurso.findByEstado(estado);
    }

    @Override
    public List<RecursoDigitalEntity> listarPorCategoria(Long idCategoria) {
        log.info("S-RD: Listando recursos por Categoría ID: {}", idCategoria);
        return repoRecurso.findByCategoriaIdCategoria(idCategoria);
    }

    @Override
    public List<RecursoDigitalEntity> buscarPorTitulo(String nombre) {
        log.info("S-RD: Buscando recursos por título LIKE: {}", nombre);
        return repoRecurso.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    public void eliminar(Long id) {
        log.warn("S-RD: Eliminando recurso ID: {}. (BORRADO FÍSICO)", id);
        repoRecurso.deleteById(id);
    }
	
    @Override
    public void eliminarLogico(Long id) {
        log.warn("S-RD: Aplicando eliminación LÓGICA al recurso ID: {}", id);
	    
        RecursoDigitalEntity recurso = repoRecurso.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recurso Digital con ID " + id + " no encontrado para eliminación."));
	   
        recurso.setEstado("I");
        repoRecurso.save(recurso);
    }
        
    @Override
    public List<RecursoDigitalEntity> buscarPorFiltrosCombinados(String nombre, String estado) {
        log.info("S-RD: Búsqueda combinada. Nombre: '{}', Estado: '{}'", nombre, estado);
        if (nombre != null && estado == null) {
            return repoRecurso.findByNombreContainingIgnoreCase(nombre);
        }
	
        if (nombre == null && estado != null) {
            return repoRecurso.findByEstado(estado);
        }
            
        if (nombre != null && estado != null) {
            return repoRecurso.findByNombreContainingIgnoreCaseAndEstado(nombre, estado);
        }
        return repoRecurso.findAll();
    }
}