package com.reactive.bootcamp.technology.domain.api;

import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;

public interface TechnologyCapacityServicePort {
    Flux<TechnologyCapacity> registerTechnologyCapacities(List<TechnologyCapacity> technologyCapacities);
    Flux<CapacityTechnologies> getTechnologiesByCapacityIds(Set<Long> capacityIds);
}