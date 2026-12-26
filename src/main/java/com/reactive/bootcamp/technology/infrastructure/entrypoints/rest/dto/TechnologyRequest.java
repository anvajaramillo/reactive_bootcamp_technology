package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TechnologyRequest(

        @NotBlank(message = "Technology name is required")
        @Size(max = 50, message = "Technology name must not exceed 50 characters")
        String name,

        @NotBlank(message = "Technology description is required")
        @Size(max = 90, message = "Technology description must not exceed 90 characters")
        String description) {
}