package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static com.reactive.bootcamp.technology.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;
import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityUseCaseTest {

    private static final Set<Long> TECHNOLOGY_IDS = Set.of(1L, 2L, 3L);
    private static final List<TechnologyCapacity> NEW_RELATIONS = createRelations(1L, 3);
    private static final List<TechnologyCapacity> SAVED_RELATIONS = List.of(
            aTechnologyCapacity().build(),
            aTechnologyCapacity().withId(2L).withTechnologyId(2L).build(),
            aTechnologyCapacity().withId(3L).withTechnologyId(3L).build());

    private static final Set<Long> CAPACITY_IDS = Set.of(1L, 2L);
    private static final TechnologyCapacity JAVA_RELATION = aTechnologyCapacity()
            .withTechnologyName("Java")
            .withTechnologyDescription("Programming language")
            .build();
    private static final TechnologyCapacity GO_RELATION = aTechnologyCapacity()
            .withId(2L)
            .withTechnologyId(2L)
            .withTechnologyName("Go")
            .withTechnologyDescription("Compiled language")
            .build();
    private static final TechnologyCapacity JAVA_RELATION_IN_SECOND_CAPACITY = aTechnologyCapacity()
            .withId(3L)
            .withCapacityId(2L)
            .withTechnologyName("Java")
            .withTechnologyDescription("Programming language")
            .build();
    private static final Technology JAVA = aTechnology().build();
    private static final Technology GO = aTechnology()
            .withId(2L)
            .withName("Go")
            .withDescription("Compiled language")
            .build();
    private static final CapacityTechnologies FIRST_CAPACITY = aCapacityTechnologies()
            .withTechnologies(List.of(GO, JAVA))
            .build();
    private static final CapacityTechnologies SECOND_CAPACITY = aCapacityTechnologies()
            .withCapacityId(2L)
            .withTechnologies(List.of(JAVA))
            .build();

    @Mock
    private TechnologyServicePort technologyServicePort;

    @Mock
    private TechnologyCapacityPersistencePort technologyCapacityPersistencePort;

    @InjectMocks
    private TechnologyCapacityUseCase technologyCapacityUseCase;

    @Test
    void shouldReturnSavedRelationsWhenAllTechnologiesExist() {
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(3L));
        when(technologyCapacityPersistencePort.saveAll(NEW_RELATIONS))
                .thenReturn(Flux.fromIterable(SAVED_RELATIONS));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(NEW_RELATIONS))
                .expectNextSequence(SAVED_RELATIONS)
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRelations")
    void shouldSaveRelationsWhenTechnologyCountIsValid(String scenario, List<TechnologyCapacity> relations,
                                                       long technologyCount) {
        when(technologyServicePort.countByIds(anySet())).thenReturn(Mono.just(technologyCount));
        when(technologyCapacityPersistencePort.saveAll(relations)).thenReturn(Flux.fromIterable(relations));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(relations))
                .expectNextSequence(relations)
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRelations")
    void shouldReturnBusinessExceptionWhenTechnologyCountIsInvalid(String scenario,
                                                                   List<TechnologyCapacity> relations) {
        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(relations))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.INVALID_PARAMETERS, exception.getTechnicalMessage());
                    assertEquals("Each capacity must have between 3 and 20 technologies", exception.getMessage());
                    assertEquals("technologyCapacities", exception.getParam());
                })
                .verify();

        verifyNoInteractions(technologyServicePort, technologyCapacityPersistencePort);
    }

    @Test
    void shouldReturnBusinessExceptionWhenTechnologyIsRepeated() {
        List<TechnologyCapacity> relations = joinRelations(createRelations(1L, 3), createRelations(1L, 1));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(relations))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.INVALID_PARAMETERS, exception.getTechnicalMessage());
                    assertEquals("A capacity must not have repeated technologies", exception.getMessage());
                    assertEquals("technologyCapacities", exception.getParam());
                })
                .verify();

        verifyNoInteractions(technologyServicePort, technologyCapacityPersistencePort);
    }

    @Test
    void shouldReturnBusinessExceptionWhenATechnologyDoesNotExist() {
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(2L));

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
        when(technologyServicePort.countByIds(TECHNOLOGY_IDS)).thenReturn(Mono.just(3L));
        when(technologyCapacityPersistencePort.saveAll(NEW_RELATIONS)).thenReturn(Flux.error(duplicatedRelation));

        StepVerifier.create(technologyCapacityUseCase.registerTechnologyCapacities(NEW_RELATIONS))
                .expectErrorMatches(error -> error == duplicatedRelation)
                .verify();
    }

    @Test
    void shouldReturnTechnologiesGroupedByCapacity() {
        when(technologyCapacityPersistencePort.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.just(GO_RELATION, JAVA_RELATION, JAVA_RELATION_IN_SECOND_CAPACITY));

        StepVerifier.create(technologyCapacityUseCase.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectNext(FIRST_CAPACITY, SECOND_CAPACITY)
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyWhenCapacitiesHaveNoTechnologies() {
        when(technologyCapacityPersistencePort.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.empty());

        StepVerifier.create(technologyCapacityUseCase.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();
    }

    @Test
    void shouldDeleteTechnologiesByCapacityIds() {
        when(technologyCapacityPersistencePort.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Mono.empty());

        StepVerifier.create(technologyCapacityUseCase.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();

        verify(technologyCapacityPersistencePort, times(1)).deleteTechnologiesByCapacityIds(CAPACITY_IDS);
    }

    private static Stream<Arguments> validRelations() {
        return Stream.of(
                arguments("capacity with 3 technologies", createRelations(1L, 3), 3L),
                arguments("capacity with 20 technologies", createRelations(1L, 20), 20L),
                arguments("two capacities with the same technologies",
                        joinRelations(createRelations(1L, 3), createRelations(2L, 3)), 3L));
    }

    private static Stream<Arguments> invalidRelations() {
        return Stream.of(
                arguments("capacity with 2 technologies", createRelations(1L, 2)),
                arguments("capacity with 21 technologies", createRelations(1L, 21)),
                arguments("only one of two capacities is valid",
                        joinRelations(createRelations(1L, 3), createRelations(2L, 2))));
    }

    private static List<TechnologyCapacity> createRelations(Long capacityId, int technologies) {
        return LongStream.rangeClosed(1, technologies)
                .mapToObj(technologyId -> aTechnologyCapacity()
                        .withId(null)
                        .withTechnologyId(technologyId)
                        .withCapacityId(capacityId)
                        .build())
                .toList();
    }

    private static List<TechnologyCapacity> joinRelations(List<TechnologyCapacity> first,
                                                          List<TechnologyCapacity> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }
}
