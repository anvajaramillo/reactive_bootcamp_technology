package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDTO(String code, String param, String message) {
}