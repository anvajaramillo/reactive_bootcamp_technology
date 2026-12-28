package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.CapacityTechnologiesResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyResponse;

import java.util.List;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyResponseBuilder.aTechnologyResponse;

public class CapacityTechnologiesResponseBuilder {

    private Long capacityId = 1L;
    private List<TechnologyResponse> technologies = List.of(aTechnologyResponse().build());

    public static CapacityTechnologiesResponseBuilder aCapacityTechnologiesResponse() {
        return new CapacityTechnologiesResponseBuilder();
    }

    public CapacityTechnologiesResponseBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityTechnologiesResponseBuilder withTechnologies(List<TechnologyResponse> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityTechnologiesResponse build() {
        return new CapacityTechnologiesResponse(capacityId, technologies);
    }
}
