package com.reactive.bootcamp.technology.application.config;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import com.reactive.bootcamp.technology.domain.spi.TechnologyPersistencePort;
import com.reactive.bootcamp.technology.domain.usecase.TechnologyCapacityUseCase;
import com.reactive.bootcamp.technology.domain.usecase.TechnologyUseCase;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.TechnologyCapacityPersistenceAdapter;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.TechnologyPersistenceAdapter;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyCapacityEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyCapacityRepository;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public TechnologyServicePort technologyServicePort(TechnologyPersistencePort technologyPersistencePort) {
        return new TechnologyUseCase(technologyPersistencePort);
    }

    @Bean
    public TechnologyCapacityServicePort technologyCapacityServicePort(
            TechnologyServicePort technologyServicePort,
            TechnologyCapacityPersistencePort technologyCapacityPersistencePort) {
        return new TechnologyCapacityUseCase(technologyServicePort, technologyCapacityPersistencePort);
    }
}