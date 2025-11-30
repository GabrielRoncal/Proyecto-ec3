package com.gab.ec3.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gab.ec3.entity.CategoriaEntity;
import com.gab.ec3.repository.ICategoriaRepository;
import com.gab.ec3.service.ICategoriaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaServiceImpl implements ICategoriaService {
    
    private final ICategoriaRepository repoCategoria;
	
    @Override
    public List<CategoriaEntity> listarTodos() {
        log.info("S-C: Listando todas las categorías");
        return repoCategoria.findAll();
    }
	
    @Override
    public List<CategoriaEntity> listarPorEstado(String estado) {
        log.info("S-C: Listando categorías por estado: {}", estado);
        return repoCategoria.findByEstado(estado);
    }

    @Override
    public List<CategoriaEntity> buscarPorFiltros(String nombre, String estado) {
        log.info("S-C: Búsqueda combinada. Nombre: '{}', Estado: '{}'", nombre, estado);
        String nombreFiltro = (nombre != null && !nombre.trim().isEmpty()) ? nombre.trim() : null;
        String estadoFiltro = (estado != null && !estado.trim().isEmpty()) ? estado.trim() : null;
        if (nombreFiltro != null && estadoFiltro != null) {
            return repoCategoria.findByNombreContainingIgnoreCaseAndEstado(nombreFiltro, estadoFiltro);
        }
		
        if (nombreFiltro != null && estadoFiltro == null) {
            return repoCategoria.findByNombreContainingIgnoreCase(nombreFiltro);
        }

        if (nombreFiltro == null && estadoFiltro != null) {
            return repoCategoria.findByEstado(estadoFiltro);
        }    
        return repoCategoria.findAll();
    }

    @Override
    public CategoriaEntity guardar(CategoriaEntity categoria) {
        log.info("S-C: Guardando/actualizando categoría: {}", categoria.getNombre());
        if (categoria.getIdCategoria() == null || categoria.getIdCategoria() == 0) {
            categoria.setEstado("A");
        }
            return repoCategoria.save(categoria);
    }

    @Override
    public Optional<CategoriaEntity> buscarPorId(Long id) {
        log.info("S-C: Buscando categoría por ID: {}", id);
        return repoCategoria.findById(id);
    }

    @Override
    public void eliminarLogico(Long id) {
        log.info("S-C: Realizando eliminación lógica de categoría ID: {}", id);
        Optional<CategoriaEntity> categoriaOpt = repoCategoria.findById(id);
        if (categoriaOpt.isPresent()) {
            CategoriaEntity entity = categoriaOpt.get();
            entity.setEstado("I");
            repoCategoria.save(entity);
        } else {
            log.warn("S-C: Intento de eliminación lógica de categoría no encontrada, ID: {}", id);
        }
    }
}