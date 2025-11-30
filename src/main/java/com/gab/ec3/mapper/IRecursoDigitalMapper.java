package com.gab.ec3.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.gab.ec3.dto.RecursoDigitalDTO;
import com.gab.ec3.entity.RecursoDigitalEntity;

@Mapper( componentModel = "spring" )
public interface IRecursoDigitalMapper {
	@Mapping(target = "categoria.idCategoria", source = "idCategoria")
	RecursoDigitalEntity toEntity(RecursoDigitalDTO dto);
	List<RecursoDigitalEntity> toEntityList(List<RecursoDigitalDTO> lista);
	@Mapping(target = "idCategoria", source = "categoria.idCategoria")
	@Mapping(target = "categoriaNombre", source = "categoria.nombre")
	RecursoDigitalDTO toDTO(RecursoDigitalEntity entity);
	List<RecursoDigitalDTO> toDTOList(List<RecursoDigitalEntity> lista);
}