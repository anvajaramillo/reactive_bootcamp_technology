package com.reactive.bootcamp.technology.domain.usecase;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.domain.spi.TechnologyCapacityPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TechnologyCapacityUseCase implements TechnologyCapacityServicePort {

    private static final int MIN_TECHNOLOGIES = 3;
    private static final int MAX_TECHNOLOGIES = 20;
    private static final String TECHNOLOGY_ID_PARAM = "technologyId";
    private static final String TECHNOLOGY_CAPACITIES_PARAM = "technologyCapacities";
    private static final String TECHNOLOGIES_NOT_FOUND = "One or more technologies do not exist";
    private static final String INVALID_TECHNOLOGY_COUNT = "Each capacity must have between "
            + MIN_TECHNOLOGIES + " and " + MAX_TECHNOLOGIES + " technologies";
    private static final String REPEATED_TECHNOLOGIES = "A capacity must not have repeated technologies";

    private final TechnologyServicePort technologyServicePort;
    private final TechnologyCapacityPersistencePort technologyCapacityPersistencePort;

    @Override
    public Flux<TechnologyCapacity> registerTechnologyCapacities(List<TechnologyCapacity> technologyCapacities) {
        if (hasRepeatedTechnologies(technologyCapacities)) {
            return Flux.error(() -> new BusinessException(
                    TechnicalMessage.INVALID_PARAMETERS, REPEATED_TECHNOLOGIES, TECHNOLOGY_CAPACITIES_PARAM));
        }
        if (!hasValidTechnologyCount(technologyCapacities)) {
            return Flux.error(() -> new BusinessException(
                    TechnicalMessage.INVALID_PARAMETERS, INVALID_TECHNOLOGY_COUNT, TECHNOLOGY_CAPACITIES_PARAM));
        }

        Set<Long> technologyIds = technologyCapacities.stream()
                .map(TechnologyCapacity::technologyId)
                .collect(Collectors.toSet());

        return technologyServicePort.countByIds(technologyIds)
                .filter(count -> count == technologyIds.size())
                .switchIfEmpty(Mono.error(() -> new BusinessException(
                        TechnicalMessage.INVALID_PARAMETERS, TECHNOLOGIES_NOT_FOUND, TECHNOLOGY_ID_PARAM)))
                .flatMapMany(count -> technologyCapacityPersistencePort.saveAll(technologyCapacities));
    }

    @Override
    public Flux<CapacityTechnologies> getTechnologiesByCapacityIds(Set<Long> capacityIds) {
        return technologyCapacityPersistencePort.findTechnologiesByCapacityIds(capacityIds)
                .bufferUntilChanged(TechnologyCapacity::capacityId)
                .map(this::toCapacityTechnologies);
    }

    @Override
    public Mono<Void> deleteTechnologiesByCapacityIds(Set<Long> capacityIds) {
        return technologyCapacityPersistencePort.deleteTechnologiesByCapacityIds(capacityIds);
    }

    private boolean hasRepeatedTechnologies(List<TechnologyCapacity> technologyCapacities) {
        return technologyCapacities.stream().distinct().count() < technologyCapacities.size();
    }

    private boolean hasValidTechnologyCount(List<TechnologyCapacity> technologyCapacities) {
        Map<Long, Set<Long>> technologiesByCapacity = technologyCapacities.stream()
                .collect(Collectors.groupingBy(
                        TechnologyCapacity::capacityId,
                        Collectors.mapping(TechnologyCapacity::technologyId, Collectors.toSet())));

        return technologiesByCapacity.values().stream()
                .allMatch(technologies -> technologies.size() >= MIN_TECHNOLOGIES
                        && technologies.size() <= MAX_TECHNOLOGIES);
    }

    private CapacityTechnologies toCapacityTechnologies(List<TechnologyCapacity> relations) {
        List<Technology> technologies = relations.stream()
                .map(Technology::aTechnology)
                .toList();

        return new CapacityTechnologies(relations.getFirst().capacityId(), technologies);
    }
}