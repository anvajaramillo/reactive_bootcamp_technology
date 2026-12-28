package com.reactive.bootcamp.technology.domain.model.builder;

import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;

public class TechnologyCapacityBuilder {

    private Long id = 1L;
    private Long technologyId = 1L;
    private Long capacityId = 1L;
    private String technologyName;
    private String technologyDescription;

    public static TechnologyCapacityBuilder aTechnologyCapacity() {
        return new TechnologyCapacityBuilder();
    }

    public TechnologyCapacityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyCapacityBuilder withTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
        return this;
    }

    public TechnologyCapacityBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public TechnologyCapacityBuilder withTechnologyName(String technologyName) {
        this.technologyName = technologyName;
        return this;
    }

    public TechnologyCapacityBuilder withTechnologyDescription(String technologyDescription) {
        this.technologyDescription = technologyDescription;
        return this;
    }

    public TechnologyCapacity build() {
        return new TechnologyCapacity(id, technologyId, capacityId, technologyName, technologyDescription);
    }
}
