package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyCapacityEntity;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyCapacityEntityMapper;
import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyCapacityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TechnologyCapacityPersistenceAdapter implements TechnologyCapacityPersistencePort {

    private static final String TECHNOLOGY_ID_PARAM = "technologyId";
    private static final String RELATION_ALREADY_EXISTS = "Technology is already associated with the capacity";

    private final TechnologyCapacityRepository technologyCapacityRepository;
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
}