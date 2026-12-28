package com.reactive.bootcamp.technology.domain.model;

public record Technology(Long id, String name, String description) {

    public static Technology aTechnology(TechnologyCapacity technologyCapacity) {
        return new Technology(technologyCapacity.technologyId(),
                technologyCapacity.technologyName(),
                technologyCapacity.technologyDescription());
    }
}
