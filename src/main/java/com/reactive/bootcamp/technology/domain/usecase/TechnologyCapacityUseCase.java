package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TechnologyCapacityUseCase implements TechnologyCapacityServicePort {

    private static final String TECHNOLOGY_ID_PARAM = "technologyId";
    private static final String TECHNOLOGIES_NOT_FOUND = "One or more technologies do not exist";

    private final TechnologyServicePort technologyServicePort;
    private final TechnologyCapacityPersistencePort technologyCapacityPersistencePort;

    @Override
    public Flux<TechnologyCapacity> registerTechnologyCapacities(List<TechnologyCapacity> technologyCapacities) {
        Set<Long> technologyIds = technologyCapacities.stream()
                .map(TechnologyCapacity::technologyId)
                .collect(Collectors.toSet());

        return technologyServicePort.countByIds(technologyIds)
                .filter(count -> count == technologyIds.size())
                .switchIfEmpty(Mono.error(() -> new BusinessException(
                        TechnicalMessage.INVALID_PARAMETERS, TECHNOLOGIES_NOT_FOUND, TECHNOLOGY_ID_PARAM)))
                .flatMapMany(count -> technologyCapacityPersistencePort.saveAll(technologyCapacities));
    }
}