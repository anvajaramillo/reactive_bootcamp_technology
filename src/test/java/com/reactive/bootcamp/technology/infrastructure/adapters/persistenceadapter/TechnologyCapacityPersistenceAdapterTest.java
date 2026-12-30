package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyCapacityEntity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyCapacityEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyCapacityRepository;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.builder.TechnologyCapacityEntityBuilder.aTechnologyCapacityEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityPersistenceAdapterTest {

    private static final List<TechnologyCapacity> NEW_RELATIONS = List.of(
            aTechnologyCapacity().withId(null).build(),
            aTechnologyCapacity().withId(null).withTechnologyId(2L).build());
    private static final TechnologyCapacity FIRST_SAVED_RELATION = aTechnologyCapacity().build();
    private static final TechnologyCapacity SECOND_SAVED_RELATION =
            aTechnologyCapacity().withId(2L).withTechnologyId(2L).build();

    private static final TechnologyCapacityEntity FIRST_ENTITY = aTechnologyCapacityEntity().build();
    private static final TechnologyCapacityEntity SECOND_ENTITY =
            aTechnologyCapacityEntity().withId(2L).withTechnologyId(2L).build();
    private static final Set<Long> CAPACITY_IDS = Set.of(1L);
    private static final TechnologyCapacityEntity JAVA_ENTITY = aTechnologyCapacityEntity()
            .withTechnologyName("Java")
            .withTechnologyDescription("Programming language")
            .build();
    private static final TechnologyCapacity JAVA_RELATION = aTechnologyCapacity()
            .withTechnologyName("Java")
            .withTechnologyDescription("Programming language")
            .build();
    private static final DataAccessResourceFailureException DATABASE_ERROR =
            new DataAccessResourceFailureException("Connection refused");

    private static final Set<Long> TECHNOLOGY_IDS = Set.of(1L, 2L);

    @Mock
    private TechnologyCapacityRepository technologyCapacityRepository;

    @Mock
    private TechnologyRepository technologyRepository;

    @Spy
    private TechnologyCapacityEntityMapper technologyCapacityEntityMapper =
            Mappers.getMapper(TechnologyCapacityEntityMapper.class);

    @InjectMocks
    private TechnologyCapacityPersistenceAdapter technologyCapacityPersistenceAdapter;

    @Test
    void shouldReturnRelationsWithGeneratedIds() {
        when(technologyCapacityRepository.saveAll(anyList())).thenReturn(Flux.just(FIRST_ENTITY, SECOND_ENTITY));

        StepVerifier.create(technologyCapacityPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectNext(FIRST_SAVED_RELATION, SECOND_SAVED_RELATION)
                .verifyComplete();
    }

    @Test
    void shouldReturnBusinessExceptionWhenRelationIsDuplicated() {
        when(technologyCapacityRepository.saveAll(anyList()))
                .thenReturn(Flux.error(new DuplicateKeyException("technology_capacity_unique")));

        StepVerifier.create(technologyCapacityPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.ALREADY_EXISTS, exception.getTechnicalMessage());
                    assertEquals("Technology is already associated with the capacity", exception.getMessage());
                    assertEquals("technologyId", exception.getParam());
                })
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenDatabaseFails() {
        when(technologyCapacityRepository.saveAll(anyList())).thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(DATABASE_ERROR, exception.getCause());
                })
                .verify();
    }

    @Test
    void shouldReturnRelationsWithTechnologyData() {
        when(technologyCapacityRepository.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.just(JAVA_ENTITY));

        StepVerifier.create(technologyCapacityPersistenceAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectNext(JAVA_RELATION)
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenQueryFails() {
        when(technologyCapacityRepository.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityPersistenceAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(DATABASE_ERROR, exception.getCause());
                })
                .verify();
    }

    @Test
    void shouldDeleteRelationsAndUnusedTechnologies() {
        when(technologyCapacityRepository.deleteByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.fromIterable(TECHNOLOGY_IDS));
        when(technologyRepository.deleteUnusedByIds(TECHNOLOGY_IDS)).thenReturn(Mono.empty());

        StepVerifier.create(technologyCapacityPersistenceAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();

        verify(technologyRepository, times(1)).deleteUnusedByIds(TECHNOLOGY_IDS);
    }

    @Test
    void shouldNotDeleteTechnologiesWhenCapacitiesHaveNoRelations() {
        when(technologyCapacityRepository.deleteByCapacityIds(CAPACITY_IDS)).thenReturn(Flux.empty());

        StepVerifier.create(technologyCapacityPersistenceAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();

        verifyNoInteractions(technologyRepository);
    }

    @Test
    void shouldReturnTechnicalExceptionWhenDeleteFails() {
        when(technologyCapacityRepository.deleteByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.fromIterable(TECHNOLOGY_IDS));
        when(technologyRepository.deleteUnusedByIds(TECHNOLOGY_IDS)).thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityPersistenceAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(DATABASE_ERROR, exception.getCause());
                })
                .verify();
    }
}
