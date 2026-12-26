package com.reactive.bootcamp.technology.infrastructure.entrypoints.handler;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.ErrorHandler;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebInputException;
import reactor.test.StepVerifier;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;

class ErrorHandlerTest {

    private static final String MESSAGE_ID = "test-001";

    @Test
    void shouldReturnBadRequestWhenConstraintsAreViolated() {
        TechnologyRequest invalidRequest = aTechnologyRequest().withName("").build();
        ConstraintViolationException error = new ConstraintViolationException(
                Validation.buildDefaultValidatorFactory().getValidator().validate(invalidRequest));

        StepVerifier.create(ErrorHandler.handle(error, MESSAGE_ID))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();
    }

    @Test
    void shouldReturnConflictWhenNameAlreadyExists() {
        BusinessException error = new BusinessException(
                TechnicalMessage.ALREADY_EXISTS, "Technology name already exists", "name");

        StepVerifier.create(ErrorHandler.handle(error, MESSAGE_ID))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.CONFLICT))
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenRequestCannotBeRead() {
        ServerWebInputException error = new ServerWebInputException("Failed to read HTTP message");

        StepVerifier.create(ErrorHandler.handle(error, MESSAGE_ID))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();
    }

    @Test
    void shouldReturnInternalErrorWhenErrorIsUnexpected() {
        IllegalStateException error = new IllegalStateException("Connection refused");

        StepVerifier.create(ErrorHandler.handle(error, MESSAGE_ID))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }
}