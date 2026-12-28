package com.reactive.bootcamp.technology.domain.model;

public record TechnologyCapacity(Long id, Long technologyId, Long capacityId, String technologyName,
                                 String technologyDescription) {
}