package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.List;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record APIResponse(
        String message,
        String identifier,
        String date,
        List<ErrorDTO> errors) {
}