package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface TechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {

    Mono<Long> countByIdIn(Set<Long> ids);
}