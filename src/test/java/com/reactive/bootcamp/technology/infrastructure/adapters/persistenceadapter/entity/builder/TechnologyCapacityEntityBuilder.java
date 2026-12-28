package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyCapacityEntity;

public class TechnologyCapacityEntityBuilder {

    private Long id = 1L;
    private Long technologyId = 1L;
    private Long capacityId = 1L;

    public static TechnologyCapacityEntityBuilder aTechnologyCapacityEntity() {
        return new TechnologyCapacityEntityBuilder();
    }

    public TechnologyCapacityEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyCapacityEntityBuilder withTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
        return this;
    }

    public TechnologyCapacityEntityBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public TechnologyCapacityEntity build() {
        return new TechnologyCapacityEntity(id, technologyId, capacityId);
    }
}