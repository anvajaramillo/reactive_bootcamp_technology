package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TechnologyMapper {

    @Mapping(target = "id", ignore = true)
    Technology toModel(TechnologyRequest request);

    TechnologyResponse toResponse(Technology technology);
}