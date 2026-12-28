package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TechnologyCapacityMapper {

    @Mapping(target = "id", ignore = true)
    TechnologyCapacity toModel(TechnologyCapacityRequest request);

    List<TechnologyCapacity> toModels(List<TechnologyCapacityRequest> requests);

    TechnologyCapacityResponse toResponse(TechnologyCapacity technologyCapacity);
}