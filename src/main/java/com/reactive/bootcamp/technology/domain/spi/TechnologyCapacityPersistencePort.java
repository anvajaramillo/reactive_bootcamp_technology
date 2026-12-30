package com.reactive.bootcamp.technology.domain.spi;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface TechnologyCapacityPersistencePort {
    Flux<TechnologyCapacity> saveAll(List<TechnologyCapacity> technologyCapacities);
    Flux<TechnologyCapacity> findTechnologiesByCapacityIds(Set<Long> capacityIds);
    Mono<Void> deleteTechnologiesByCapacityIds(Set<Long> capacityIds);
}