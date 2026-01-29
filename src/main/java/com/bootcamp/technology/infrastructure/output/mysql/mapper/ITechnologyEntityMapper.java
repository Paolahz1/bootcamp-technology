package com.bootcamp.technology.infrastructure.output.mysql.mapper;

import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.infrastructure.output.mysql.entity.TechnologyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ITechnologyEntityMapper {
    
    TechnologyEntity toEntity(Technology technology);
    
    Technology toDomain(TechnologyEntity entity);
}
