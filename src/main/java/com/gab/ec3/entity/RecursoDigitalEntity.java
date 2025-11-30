package com.gab.ec3.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="recursodigital")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString 
public class RecursoDigitalEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id_recurso")
	private Long idRecurso;
	
	@Column(name="nombre", length = 120, nullable = false)
	private String nombre;
	
	@Column(name="url_ruta", length = 500, nullable = false)
	private String urlRuta;
	
	@Column(name="descripcion")
	private String descripcion;
	
	@Column(name="estado", length = 1, nullable = false)
	private String estado;
	
	@ManyToOne
	@JoinColumn(name="id_categoria", nullable = false)
	private CategoriaEntity categoria;
}