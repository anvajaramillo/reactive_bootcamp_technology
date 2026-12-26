package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {
}