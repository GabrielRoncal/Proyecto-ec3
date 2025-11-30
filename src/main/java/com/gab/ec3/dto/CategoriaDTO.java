package com.gab.ec3.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CategoriaDTO {
	private Long idCategoria;
	@NotBlank(message = "El nombre de la categoría es obligatorio")
	@Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")
	private String nombre;
	private String descripcion;
	private String estado;
}