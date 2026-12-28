package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;

public class TechnologyCapacityResponseBuilder {

    private Long id = 1L;
    private Long technologyId = 1L;
    private Long capacityId = 1L;

    public static TechnologyCapacityResponseBuilder aTechnologyCapacityResponse() {
        return new TechnologyCapacityResponseBuilder();
    }

    public TechnologyCapacityResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyCapacityResponseBuilder withTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
        return this;
    }

    public TechnologyCapacityResponseBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public TechnologyCapacityResponse build() {
        return new TechnologyCapacityResponse(id, technologyId, capacityId);
    }
}