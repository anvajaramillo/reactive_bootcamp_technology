package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyCapacityEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TechnologyCapacityEntityMapper {

    TechnologyCapacity toModel(TechnologyCapacityEntity entity);
    TechnologyCapacityEntity toEntity(TechnologyCapacity technologyCapacity);
    List<TechnologyCapacityEntity> toEntities(List<TechnologyCapacity> technologyCapacities);
}