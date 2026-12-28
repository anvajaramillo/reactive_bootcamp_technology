package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TechnologyCapacitiesRequest(

        @NotEmpty(message = "Technology capacities are required")
        List<@NotNull(message = "Technology capacity must not be null") @Valid TechnologyCapacityRequest>
        technologyCapacities) {
}