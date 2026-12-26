package com.reactive.bootcamp.technology.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalMessage {

    CREATED("201", "Resource created successfully"),
    INVALID_PARAMETERS("400", "Bad Parameters, please verify data"),
    ALREADY_EXISTS("409", "Resource already exists"),
    INTERNAL_ERROR("500", "Something went wrong, please try again");

    private final String code;
    private final String message;
}
