package com.reactive.bootcamp.technology.domain.spi;

import com.reactive.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface TechnologyPersistencePort {
    Mono<Technology> save(Technology technology);
    Mono<Long> countByIds(Set<Long> ids);
}
