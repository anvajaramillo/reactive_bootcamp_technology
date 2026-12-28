package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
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
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Set;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;
import static com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.builder.TechnologyEntityBuilder.aTechnologyEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyPersistenceAdapterTest {

    private static final Technology NEW_TECHNOLOGY = aTechnology().withId(null).build();
    private static final Technology SAVED_TECHNOLOGY = aTechnology().build();
    private static final Set<Long> TECHNOLOGY_IDS = Set.of(1L, 2L);

    @Mock
    private TechnologyRepository technologyRepository;

    @Spy
    private TechnologyEntityMapper technologyEntityMapper = Mappers.getMapper(TechnologyEntityMapper.class);

    @InjectMocks
    private TechnologyPersistenceAdapter technologyPersistenceAdapter;

    @Test
    void shouldReturnTechnologyWithGeneratedId() {
        when(technologyRepository.save(any(TechnologyEntity.class)))
                .thenReturn(Mono.just(aTechnologyEntity().build()));

        StepVerifier.create(technologyPersistenceAdapter.save(NEW_TECHNOLOGY))
                .expectNext(SAVED_TECHNOLOGY)
                .verifyComplete();
    }

    @Test
    void shouldReturnBusinessExceptionWhenNameIsDuplicated() {
        when(technologyRepository.save(any(TechnologyEntity.class)))
                .thenReturn(Mono.error(new DuplicateKeyException("technologies_unique")));

        StepVerifier.create(technologyPersistenceAdapter.save(NEW_TECHNOLOGY))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.ALREADY_EXISTS, exception.getTechnicalMessage());
                    assertEquals("Technology name already exists", exception.getMessage());
                    assertEquals("name", exception.getParam());
                })
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenDatabaseFails() {
        DataAccessResourceFailureException databaseError =
                new DataAccessResourceFailureException("Connection refused");
        when(technologyRepository.save(any(TechnologyEntity.class))).thenReturn(Mono.error(databaseError));

        StepVerifier.create(technologyPersistenceAdapter.save(NEW_TECHNOLOGY))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(databaseError, exception.getCause());
                })
                .verify();
    }

    @Test
    void shouldReturnNumberOfTechnologiesFound() {
        when(technologyRepository.countByIdIn(TECHNOLOGY_IDS)).thenReturn(Mono.just(2L));

        StepVerifier.create(technologyPersistenceAdapter.countByIds(TECHNOLOGY_IDS))
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenCountFails() {
        DataAccessResourceFailureException databaseError =
                new DataAccessResourceFailureException("Connection refused");
        when(technologyRepository.countByIdIn(TECHNOLOGY_IDS)).thenReturn(Mono.error(databaseError));

        StepVerifier.create(technologyPersistenceAdapter.countByIds(TECHNOLOGY_IDS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(databaseError, exception.getCause());
                })
                .verify();
    }
}