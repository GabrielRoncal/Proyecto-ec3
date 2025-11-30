package com.gab.ec3.controller;

import java.util.Optional;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gab.ec3.dto.CategoriaDTO;
import com.gab.ec3.entity.CategoriaEntity;
import com.gab.ec3.mapper.ICategoriaMapper;
import com.gab.ec3.service.ICategoriaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor; 
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Slf4j
public class CategoriaController {

	private final ICategoriaService serviceCategoria;
	private final ICategoriaMapper mapperCategoria;
        
        @GetMapping({"", "/listado"})
        public String listar(
                Model model,
                @RequestParam(value = "nombre", required = false) String filtroNombre,
                @RequestParam(value = "estado", required = false) String filtroEstado
        ) {
            log.info("C-CAT: Accediendo a la vista de listado de categorías con filtros.");
            List<CategoriaEntity> listaEntidades;
            if ((filtroNombre != null && !filtroNombre.trim().isEmpty()) || 
                    (filtroEstado != null && !filtroEstado.isEmpty())) {
                listaEntidades = serviceCategoria.buscarPorFiltros(filtroNombre, filtroEstado);
                log.info("C-CAT: Aplicando filtros: Nombre='{}', Estado='{}'. Resultados: {}", 
                        filtroNombre, filtroEstado, listaEntidades.size());
            } else {
                listaEntidades = serviceCategoria.listarTodos();
                log.info("C-CAT: Listando todos sin filtros.");
            }
            model.addAttribute("listaCategorias", mapperCategoria.toDTOList(listaEntidades));
            model.addAttribute("titulo", "Listado de Categorías");
            model.addAttribute("filtroNombre", filtroNombre);
            model.addAttribute("filtroEstado", filtroEstado);
            return "categorias/listado";
        }

        @GetMapping("/formulario")
        public String mostrarFormulario(
                @RequestParam(value = "id", required = false) Long idCategoria, 
                Model model
        ) {
            CategoriaDTO categoriaDTO;
            if (model.containsAttribute("categoriaDTO")) {
                categoriaDTO = (CategoriaDTO) model.getAttribute("categoriaDTO");
                log.info("C-CAT: Repoblando formulario después de error POST. ID: {}", categoriaDTO.getIdCategoria());
            } 
            else if (idCategoria != null) {
                Optional<CategoriaEntity> categoriaOpt = serviceCategoria.buscarPorId(idCategoria);

                if (categoriaOpt.isEmpty()) {
                    log.warn("C-CAT: Categoría ID {} no encontrada. Iniciando nuevo registro.", idCategoria);
                    categoriaDTO = new CategoriaDTO();
                    model.addAttribute("errorMessage", "Categoría ID " + idCategoria + " no encontrada. Registre una nueva.");
                } else {
                    log.info("C-CAT: Abriendo formulario para EDICIÓN de Categoría ID: {}", idCategoria);
                    categoriaDTO = mapperCategoria.toDTO(categoriaOpt.get());
                }
            } 
            else {
                log.info("C-CAT: Abriendo formulario para NUEVO REGISTRO.");
                categoriaDTO = new CategoriaDTO();
                categoriaDTO.setEstado("A");
            }
            model.addAttribute("categoriaDTO", categoriaDTO);
            if (categoriaDTO.getIdCategoria() != null) {
                model.addAttribute("titulo", "Editar Categoría ID: " + categoriaDTO.getIdCategoria());
            } else {
                model.addAttribute("titulo", "Registrar Nueva Categoría");
            }
            return "categorias/formulario";
        }

        @GetMapping("/editar/{id}")
        public String editarCategoria(@PathVariable Long id, Model model) {
            Optional<CategoriaEntity> categoriaOpt = serviceCategoria.buscarPorId(id);
            if (categoriaOpt.isEmpty()) {
                return "redirect:/categorias/listado";
            }

            CategoriaDTO dto = mapperCategoria.toDTO(categoriaOpt.get());

            model.addAttribute("categoriaDTO", dto);
            model.addAttribute("titulo", "Editar Categoría ID: " + id);
            return "categorias/formulario";
        }

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("categoriaDTO") CategoriaDTO dto,
	                      BindingResult result, 									
	                      RedirectAttributes redirectAttributes) {
		log.info("C-CAT: Procesando formulario para guardar/editar Categoría: {}", dto.getNombre());
		if (result.hasErrors()) {
		    return "categorias/formulario"; 
		}

		try {
			var entidad = mapperCategoria.toEntity(dto);
			serviceCategoria.guardar(entidad);
			
			String mensaje = (dto.getIdCategoria() == null) ? 
			                 "Categoría registrada con éxito." : "Categoría ID " + dto.getIdCategoria() + " actualizada con éxito.";
			redirectAttributes.addFlashAttribute("successMessage", mensaje);
			return "redirect:/categorias/listado"; 

		} catch (Exception e) {
			log.error("C-CAT: Error al guardar Categoría: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("errorMessage", "Error al guardar la categoría: Ya existe una categoría con ese nombre.");
            redirectAttributes.addFlashAttribute("categoriaDTO", dto);
			return "redirect:/categorias/formulario";
		}
	}

	@GetMapping("/eliminar/{id}")
	public String eliminarLogico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			serviceCategoria.eliminarLogico(id);
			redirectAttributes.addFlashAttribute("successMessage", "Categoría ID " + id + " inactivada con éxito.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage", "Error al inactivar la categoría ID " + id + ".");
		}
		return "redirect:/categorias/listado";
	}

	@GetMapping("/activar/{id}")
	public String activarLogico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			Optional<CategoriaEntity> categoriaOpt = serviceCategoria.buscarPorId(id);
			if (categoriaOpt.isPresent()) {
				CategoriaEntity categoria = categoriaOpt.get();
				categoria.setEstado("A"); // Activar
				serviceCategoria.guardar(categoria);
				redirectAttributes.addFlashAttribute("successMessage", "Categoría ID " + id + " activada con éxito.");
			} else {
				redirectAttributes.addFlashAttribute("errorMessage", "Categoría ID " + id + " no encontrada.");
			}
		} catch (Exception e) {
			log.error("Error al activar la categoría: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("errorMessage", "Error al activar la categoría ID " + id + ".");
		}
		return "redirect:/categorias/listado";
	}

        @GetMapping("/detalle/{id}")
        public String verDetalle(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
            Optional<CategoriaEntity> categoriaOpt = serviceCategoria.buscarPorId(id);

            if (categoriaOpt.isEmpty()) {
                log.warn("C-CAT: Detalle solicitado para ID no encontrado: {}", id);
                redirectAttributes.addFlashAttribute("errorMessage", "Categoría ID " + id + " no encontrada.");
                return "redirect:/categorias/listado";
            }

            CategoriaEntity categoria = categoriaOpt.get(); 

            model.addAttribute("categoria", categoria);
            model.addAttribute("titulo", "Detalle de Categoría: " + categoria.getNombre());
            
            return "categorias/detalle"; 
        }
}