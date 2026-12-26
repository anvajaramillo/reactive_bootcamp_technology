package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.List;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record APIResponse<T>(
        String code,
        String message,
        String identifier,
        String date,
        T data,
        List<ErrorDTO> errors) {
}