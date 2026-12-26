package com.reactive.bootcamp.technology.domain.spi;

import com.reactive.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Mono;

public interface TechnologyPersistencePort {
    Mono<Technology> save(Technology technology);
}
