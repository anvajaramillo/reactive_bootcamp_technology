package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityRequest;

public class TechnologyCapacityRequestBuilder {

    private Long technologyId = 1L;
    private Long capacityId = 1L;

    public static TechnologyCapacityRequestBuilder aTechnologyCapacityRequest() {
        return new TechnologyCapacityRequestBuilder();
    }

    public TechnologyCapacityRequestBuilder withTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
        return this;
    }

    public TechnologyCapacityRequestBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public TechnologyCapacityRequest build() {
        return new TechnologyCapacityRequest(technologyId, capacityId);
    }
}