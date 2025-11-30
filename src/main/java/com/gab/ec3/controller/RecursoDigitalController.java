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

import com.gab.ec3.dto.RecursoDigitalDTO;
import com.gab.ec3.mapper.IRecursoDigitalMapper;
import com.gab.ec3.service.ICategoriaService;
import com.gab.ec3.service.IRecursoDigitalService;
import com.gab.ec3.entity.RecursoDigitalEntity;
import com.gab.ec3.exception.CategoriaNoEncontradaException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Controller
@RequestMapping("/recursos")
@RequiredArgsConstructor
@Slf4j
public class RecursoDigitalController {

	private final IRecursoDigitalService serviceRecurso;
	private final ICategoriaService serviceCategoria;
	private final IRecursoDigitalMapper mapperRecurso;

	@GetMapping({"", "/listado"})
        public String listar(Model model,
                @RequestParam(value = "titulo", required = false) String filtroTitulo,
                @RequestParam(value = "estado", required = false) String filtroEstado
            ) {
                    log.info("C-RD: Accediendo a la vista de listado. Título: '{}', Estado: '{}'", filtroTitulo, filtroEstado);

                    String tituloLimpio = (filtroTitulo != null && !filtroTitulo.trim().isEmpty()) ? filtroTitulo.trim() : null;
                    String estadoLimpio = (filtroEstado != null && !filtroEstado.trim().isEmpty()) ? filtroEstado.trim() : null;

                    List<RecursoDigitalEntity> listaEntidades;
                    if (tituloLimpio != null || estadoLimpio != null) {
                            listaEntidades = serviceRecurso.buscarPorFiltrosCombinados(tituloLimpio, estadoLimpio);
                    } else {
                            listaEntidades = serviceRecurso.listarTodos();
                    }

                    model.addAttribute("recursos", mapperRecurso.toDTOList(listaEntidades));
                    model.addAttribute("filtroTitulo", tituloLimpio);
                    model.addAttribute("filtroEstado", estadoLimpio);
                    model.addAttribute("titulo", "Listado de Recursos Digitales");

                    return "recursos/listado";
            }

        @GetMapping("/formulario")
        public String mostrarFormulario(Model model, @RequestParam(value = "id", required = false) Long id) {
            log.info("C-RD: Accediendo al formulario. ID a editar: {}", id);
            RecursoDigitalDTO dto;
            if (id != null) {
                Optional<RecursoDigitalEntity> recursoOpt = serviceRecurso.buscarPorId(id);
                if (recursoOpt.isEmpty()) {
                    return "redirect:/recursos/listado";
                }
                dto = mapperRecurso.toDTO(recursoOpt.get());
                model.addAttribute("titulo", "Editar Recurso Digital ID: " + id);
            } else {
                dto = RecursoDigitalDTO.builder().estado("A").build();
                model.addAttribute("titulo", "Registrar Nuevo Recurso Digital");
            }

            model.addAttribute("recursoDigitalDTO", dto);
            model.addAttribute("categorias", serviceCategoria.listarTodos());
            return "recursos/formulario";
        }

        @PostMapping("/guardar")
        public String guardar(@Valid @ModelAttribute("recursoDigitalDTO") RecursoDigitalDTO dto,
                BindingResult result,
                Model model) {
            log.info("C-RD: Procesando formulario para guardar/editar Recurso: {}", dto.getNombre());
            if (result.hasErrors()) {
                model.addAttribute("categorias", serviceCategoria.listarTodos());
                return "recursos/formulario";
            }
            var entidad = mapperRecurso.toEntity(dto);
            serviceRecurso.guardar(entidad);
            return "redirect:/recursos/listado";
        }

        @GetMapping("/eliminar/{id}")
        public String eliminarLogico(@PathVariable Long id) {
            serviceRecurso.eliminarLogico(id);
            return "redirect:/recursos/listado";
        }
    
        @GetMapping("/eliminar-fisico/{id}")
        public String eliminarFisico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
            try {
                serviceRecurso.eliminar(id);
                redirectAttributes.addFlashAttribute("successMessage", "Recurso ID " + id + " eliminado permanentemente.");
            } catch (Exception e) {
                log.error("C-RD: Error al eliminar físicamente recurso ID {}: {}", id, e.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar permanentemente el recurso ID " + id + ".");
            }
            return "redirect:/recursos/listado";
        }

        @GetMapping("/activar/{id}")
        public String activarLogico(@PathVariable Long id) {
            try {
                Optional<RecursoDigitalEntity> recursoOpt = serviceRecurso.buscarPorId(id);
                if (recursoOpt.isPresent()) {
                    RecursoDigitalEntity recurso = recursoOpt.get();
                    recurso.setEstado("A");
                    serviceRecurso.guardar(recurso);
                }
            } catch (Exception e) {
                log.error("Error al activar el recurso: {}", e.getMessage());
            }
            return "redirect:/recursos/listado";
        }

        @ExceptionHandler(CategoriaNoEncontradaException.class)
        public String manejarCategoriaNoEncontrada(CategoriaNoEncontradaException ex, Model model,
                @ModelAttribute("recursoDigitalDTO") RecursoDigitalDTO dto) {
            log.error("C-RD: Error de Negocio: {}", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("recursoDigitalDTO", dto);
            model.addAttribute("categorias", serviceCategoria.listarTodos());
            model.addAttribute("titulo", "Error al Guardar Recurso");
            return "recursos/formulario";
        }
}