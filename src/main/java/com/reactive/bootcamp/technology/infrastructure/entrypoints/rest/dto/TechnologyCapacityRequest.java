package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotNull;

public record TechnologyCapacityRequest(

        @NotNull(message = "Technology id is required")
        Long technologyId,

        @NotNull(message = "Capacity id is required")
        Long capacityId) {
}