package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyCapacityEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.Collection;

public interface TechnologyCapacityRepository extends ReactiveCrudRepository<TechnologyCapacityEntity, Long> {

    @Query("""
            SELECT tc.id, tc.capacity_id, t.id as technology_id, t.name as technology_name, t.description as technology_description
            FROM technology_capacity tc
            JOIN technology t ON t.id = tc.technology_id
            WHERE tc.capacity_id IN (:capacityIds)
            ORDER BY tc.capacity_id, t.name
            """)
    Flux<TechnologyCapacityEntity> findTechnologiesByCapacityIds(Collection<Long> capacityIds);

    @Query("""
            DELETE FROM technology_capacity
            WHERE capacity_id IN (:capacityIds)
            RETURNING technology_id
            """)
    Flux<Long> deleteByCapacityIds(Collection<Long> capacityIds);
}