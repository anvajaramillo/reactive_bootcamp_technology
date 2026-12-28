package com.reactive.bootcamp.technology.domain.model.builder;

import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.Technology;

import java.util.List;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;

public class CapacityTechnologiesBuilder {

    private Long capacityId = 1L;
    private List<Technology> technologies = List.of(aTechnology().build());

    public static CapacityTechnologiesBuilder aCapacityTechnologies() {
        return new CapacityTechnologiesBuilder();
    }

    public CapacityTechnologiesBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityTechnologiesBuilder withTechnologies(List<Technology> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityTechnologies build() {
        return new CapacityTechnologies(capacityId, technologies);
    }
}
