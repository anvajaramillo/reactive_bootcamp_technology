package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CapacityIdsRequest(

        @NotEmpty(message = "Capacity ids are required")
        Set<Long> capacityIds) {
}