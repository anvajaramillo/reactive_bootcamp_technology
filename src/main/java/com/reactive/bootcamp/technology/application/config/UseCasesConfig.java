package com.reactive.bootcamp.technology.application.config;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.spi.TechnologyPersistencePort;
import com.reactive.bootcamp.technology.domain.usecase.TechnologyUseCase;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.TechnologyPersistenceAdapter;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public TechnologyPersistencePort technologyPersistencePort(TechnologyRepository technologyRepository,
                                                               TechnologyEntityMapper technologyEntityMapper) {
        return new TechnologyPersistenceAdapter(technologyRepository, technologyEntityMapper);
    }

    @Bean
    public TechnologyServicePort technologyServicePort(TechnologyPersistencePort technologyPersistencePort) {
        return new TechnologyUseCase(technologyPersistencePort);
    }
}