package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityUseCaseTest {

    private static final Set<Long> TECHNOLOGY_IDS = Set.of(1L, 2L);
    private static final List<TechnologyCapacity> NEW_RELATIONS = List.of(
            aTechnologyCapacity().withId(null).build(),
            aTechnologyCapacity().withId(null).withTechnologyId(2L).build());
    private static final TechnologyCapacity FIRST_SAVED_RELATION = aTechnologyCapacity().build();
    private static final TechnologyCapacity SECOND_SAVED_RELATION =
            aTechnologyCapacity().withId(2L).withTechnologyId(2L).build();

    @Mock
    private TechnologyServicePort technologyServicePort;

    @Mock
    private TechnologyCapacityPersistencePort technologyCapacityPersistencePort;

    @InjectMocks
    private TechnologyCapacityUseCase technologyCapacityUseCase;

    @Test
    void shouldReturnSavedRelationsWhenAllTechnologiesExist() {
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(2L));
        when(technologyCapacityPersistencePort.saveAll(NEW_RELATIONS))
                .thenReturn(Flux.just(FIRST_SAVED_RELATION, SECOND_SAVED_RELATION));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(NEW_RELATIONS))
                .expectNext(FIRST_SAVED_RELATION, SECOND_SAVED_RELATION)
                .verifyComplete();
    }

    @Test
    void shouldCountTechnologyOnceWhenItBelongsToSeveralCapacities() {
        List<TechnologyCapacity> relations = List.of(
                aTechnologyCapacity().withId(null).build(),
                aTechnologyCapacity().withId(null).withCapacityId(2L).build());
        TechnologyCapacity relationWithSecondCapacity =
                aTechnologyCapacity().withId(2L).withCapacityId(2L).build();
        when(technologyServicePort.countByIds(Set.of(1L))).thenReturn(Mono.just(1L));
        when(technologyCapacityPersistencePort.saveAll(relations))
                .thenReturn(Flux.just(FIRST_SAVED_RELATION, relationWithSecondCapacity));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(relations))
                .expectNext(FIRST_SAVED_RELATION, relationWithSecondCapacity)
                .verifyComplete();
    }

    @Test
    void shouldReturnBusinessExceptionWhenATechnologyDoesNotExist() {
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(1L));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(NEW_RELATIONS))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.INVALID_PARAMETERS, exception.getTechnicalMessage());
                    assertEquals("One or more technologies do not exist", exception.getMessage());
                    assertEquals("technologyId", exception.getParam());
                })
                .verify();

        verifyNoInteractions(technologyCapacityPersistencePort);
    }

    @Test
    void shouldPropagateErrorWhenRelationAlreadyExists() {
        BusinessException duplicatedRelation = new BusinessException(TechnicalMessage.ALREADY_EXISTS,
                "Technology is already associated with the capacity", "technologyId");
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(2L));
        when(technologyCapacityPersistencePort.saveAll(NEW_RELATIONS)).thenReturn(Flux.error(duplicatedRelation));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(NEW_RELATIONS))
                .expectErrorMatches(error -> error == duplicatedRelation)
                .verify();
    }
}