package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyCapacityEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyCapacityRepository;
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
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.builder.TechnologyCapacityEntityBuilder.aTechnologyCapacityEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityPersistenceAdapterTest {

    private static final List<TechnologyCapacity> NEW_RELATIONS = List.of(
            aTechnologyCapacity().withId(null).build(),
            aTechnologyCapacity().withId(null).withTechnologyId(2L).build());
    private static final TechnologyCapacity FIRST_SAVED_RELATION = aTechnologyCapacity().build();
    private static final TechnologyCapacity SECOND_SAVED_RELATION =
            aTechnologyCapacity().withId(2L).withTechnologyId(2L).build();

    @Mock
    private TechnologyCapacityRepository technologyCapacityRepository;

    @Spy
    private TechnologyCapacityEntityMapper technologyCapacityEntityMapper =
            Mappers.getMapper(TechnologyCapacityEntityMapper.class);

    @InjectMocks
    private TechnologyCapacityPersistenceAdapter technologyCapacityPersistenceAdapter;

    @Test
    void shouldReturnRelationsWithGeneratedIds() {
        when(technologyCapacityRepository.saveAll(anyList())).thenReturn(Flux.just(
                aTechnologyCapacityEntity().build(),
                aTechnologyCapacityEntity().withId(2L).withTechnologyId(2L).build()));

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
        DataAccessResourceFailureException databaseError =
                new DataAccessResourceFailureException("Connection refused");
        when(technologyCapacityRepository.saveAll(anyList())).thenReturn(Flux.error(databaseError));

        StepVerifier.create(technologyCapacityPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(databaseError, exception.getCause());
                })
                .verify();
    }
}