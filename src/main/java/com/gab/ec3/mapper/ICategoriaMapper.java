package com.gab.ec3.mapper;

import java.util.List;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.gab.ec3.dto.CategoriaDTO;
import com.gab.ec3.entity.CategoriaEntity;

@Mapper(componentModel = "spring") 
public interface ICategoriaMapper { 
    ICategoriaMapper INSTANCE = Mappers.getMapper(ICategoriaMapper.class); 
    CategoriaDTO toDTO(CategoriaEntity entity);

    @InheritInverseConfiguration
    CategoriaEntity toEntity(CategoriaDTO dto);
    List<CategoriaDTO> toDTOList(List<CategoriaEntity> entityList);
    List<CategoriaEntity> toEntityList(List<CategoriaDTO> dtoList);
}