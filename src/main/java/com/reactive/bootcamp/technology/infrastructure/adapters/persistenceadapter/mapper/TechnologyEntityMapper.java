package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.builder.TechnologyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TechnologyEntityMapper {
    Technology toModel(TechnologyEntity entity);
    TechnologyEntity toEntity(Technology technology);
}