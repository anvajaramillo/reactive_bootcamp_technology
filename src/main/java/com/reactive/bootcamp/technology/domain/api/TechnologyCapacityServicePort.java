package com.reactive.bootcamp.technology.domain.api;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import reactor.core.publisher.Flux;

import java.util.List;

public interface TechnologyCapacityServicePort {
    Flux<TechnologyCapacity> registerTechnologyCapacities(List<TechnologyCapacity> technologyCapacities);
}