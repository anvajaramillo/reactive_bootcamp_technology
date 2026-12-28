package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.domain.spi.TechnologyPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Set;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyUseCaseTest {

    private static final Technology NEW_TECHNOLOGY = aTechnology().withId(null).build();
    private static final Technology SAVED_TECHNOLOGY = aTechnology().build();

    @Mock
    private TechnologyPersistencePort technologyPersistencePort;

    @InjectMocks
    private TechnologyUseCase technologyUseCase;

    @Test
    void shouldReturnSavedTechnology() {
        when(technologyPersistencePort.save(NEW_TECHNOLOGY)).thenReturn(Mono.just(SAVED_TECHNOLOGY));

        StepVerifier.create(technologyUseCase.registerTechnology(NEW_TECHNOLOGY))
                .expectNext(SAVED_TECHNOLOGY)
                .verifyComplete();
    }

    @Test
    void shouldPropagateErrorWhenNameAlreadyExists() {
        BusinessException duplicatedName = new BusinessException(
                TechnicalMessage.ALREADY_EXISTS, "Technology name already exists", "name");
        when(technologyPersistencePort.save(NEW_TECHNOLOGY)).thenReturn(Mono.error(duplicatedName));

        StepVerifier.create(technologyUseCase.registerTechnology(NEW_TECHNOLOGY))
                .expectErrorMatches(error -> error == duplicatedName)
                .verify();
    }

    @Test
    void shouldReturnNumberOfTechnologiesFound() {
        Set<Long> ids = Set.of(1L, 2L);
        when(technologyPersistencePort.countByIds(ids)).thenReturn(Mono.just(2L));

        StepVerifier.create(technologyUseCase.countByIds(ids))
                .expectNext(2L)
                .verifyComplete();
    }
}