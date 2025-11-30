package com.gab.ec3.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecursoDigitalDTO {
	
	private Long idRecurso;

	@NotBlank(message = "El título del recurso es obligatorio")
	@Size(min = 5, message = "El título debe tener al menos 5 caracteres")
	private String nombre;
	
	@NotBlank(message = "La URL o ruta es obligatoria")
	@Size(max = 500, message = "La URL/Ruta no debe exceder los 500 caracteres")
	private String urlRuta;
	
	private String descripcion;
	
	private String estado;

	@NotNull(message = "La categoría asociada es obligatoria")
	@Min(value = 1, message = "Debe seleccionar una categoría válida")
	private Long idCategoria;

	private String categoriaNombre; 
}