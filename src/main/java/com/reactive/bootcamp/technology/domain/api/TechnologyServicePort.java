package com.reactive.bootcamp.technology.domain.api;

import com.reactive.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface TechnologyServicePort {
    Mono<Technology> registerTechnology(Technology technology);
    Mono<Long> countByIds(Set<Long> ids);
}
