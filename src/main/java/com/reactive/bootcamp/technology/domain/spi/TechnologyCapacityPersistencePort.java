package com.reactive.bootcamp.technology.domain.spi;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import reactor.core.publisher.Flux;

import java.util.List;

public interface TechnologyCapacityPersistencePort {
    Flux<TechnologyCapacity> saveAll(List<TechnologyCapacity> technologyCapacities);
}