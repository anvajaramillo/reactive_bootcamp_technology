package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.domain.spi.TechnologyPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class TechnologyUseCase implements TechnologyServicePort {

    private final TechnologyPersistencePort technologyPersistencePort;

    @Override
    public Mono<Technology> registerTechnology(Technology technology) {
        return technologyPersistencePort.save(technology);
    }
}