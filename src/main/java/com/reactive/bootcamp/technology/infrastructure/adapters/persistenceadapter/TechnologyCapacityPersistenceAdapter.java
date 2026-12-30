package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyCapacityEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyCapacityRepository;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TechnologyCapacityPersistenceAdapter implements TechnologyCapacityPersistencePort {

    private static final String TECHNOLOGY_ID_PARAM = "technologyId";
    private static final String RELATION_ALREADY_EXISTS = "Technology is already associated with the capacity";

    private final TechnologyCapacityRepository technologyCapacityRepository;
    private final TechnologyRepository technologyRepository;
    private final TechnologyCapacityEntityMapper technologyCapacityEntityMapper;

    @Override
    @Transactional
    public Flux<TechnologyCapacity> saveAll(List<TechnologyCapacity> technologyCapacities) {
        return technologyCapacityRepository.saveAll(technologyCapacityEntityMapper.toEntities(technologyCapacities))
                .map(technologyCapacityEntityMapper::toModel)
                .onErrorMap(DuplicateKeyException.class, ex -> new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, RELATION_ALREADY_EXISTS, TECHNOLOGY_ID_PARAM))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Flux<TechnologyCapacity> findTechnologiesByCapacityIds(Set<Long> capacityIds) {
        return technologyCapacityRepository.findTechnologiesByCapacityIds(capacityIds)
                .map(technologyCapacityEntityMapper::toModel)
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    @Transactional
    public Mono<Void> deleteTechnologiesByCapacityIds(Set<Long> capacityIds) {
        return technologyCapacityRepository.deleteByCapacityIds(capacityIds)
                .collect(Collectors.toSet())
                .filter(technologyIds -> !technologyIds.isEmpty())
                .flatMap(technologyRepository::deleteUnusedByIds)
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }
}