package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.CapacityTechnologiesResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TechnologyCapacityMapper {

    TechnologyCapacity toModel(TechnologyCapacityRequest request);

    List<TechnologyCapacity> toModels(List<TechnologyCapacityRequest> requests);

    TechnologyCapacityResponse toResponse(TechnologyCapacity technologyCapacity);

    CapacityTechnologiesResponse toResponse(CapacityTechnologies capacityTechnologies);
}