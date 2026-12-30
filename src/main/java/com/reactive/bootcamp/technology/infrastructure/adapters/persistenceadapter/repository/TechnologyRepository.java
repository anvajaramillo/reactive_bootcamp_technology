package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface TechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {

    Mono<Long> countByIdIn(Set<Long> ids);

    @Modifying
    @Query("""
            DELETE FROM technology t
            WHERE t.id IN (:ids)
              AND NOT EXISTS (
                  SELECT 1
                  FROM technology_capacity tc
                  WHERE tc.technology_id = t.id)
            """)
    Mono<Void> deleteUnusedByIds(Set<Long> ids);
}