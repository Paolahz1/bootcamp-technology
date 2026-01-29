package com.bootcamp.technology.application.mapper;

import com.bootcamp.technology.application.dto.CreateTechnologyRequest;
import com.bootcamp.technology.application.dto.TechnologyResponse;
import com.bootcamp.technology.domain.model.Technology;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ITechnologyApplicationMapper {
    @Mapping(target = "id", ignore = true)
    Technology toDomain(CreateTechnologyRequest request);
    
    TechnologyResponse toResponse(Technology technology);
}
