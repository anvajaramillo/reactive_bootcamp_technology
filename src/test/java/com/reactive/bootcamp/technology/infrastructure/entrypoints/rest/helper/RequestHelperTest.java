package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestHelperTest {

    private static final String MESSAGE_ID = "test-001";

    private final RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void shouldReturnBodyWhenItIsValid() {
        TechnologyRequest validRequest = aTechnologyRequest().build();
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(validRequest));

        StepVerifier.create(requestHelper.getValidBody(request, TechnologyRequest.class))
                .expectNext(validRequest)
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenBodyIsInvalid() {
        TechnologyRequest invalidRequest = aTechnologyRequest().withName("").build();
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(invalidRequest));

        StepVerifier.create(requestHelper.getValidBody(request, TechnologyRequest.class))
                .expectError(ConstraintViolationException.class)
                .verify();
    }

    @Test
    void shouldReturnInputErrorWhenBodyIsMissing() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.empty());

        StepVerifier.create(requestHelper.getValidBody(request, TechnologyRequest.class))
                .expectErrorSatisfies(error -> {
                    ServerWebInputException exception = assertInstanceOf(ServerWebInputException.class, error);
                    assertEquals("Request body is required", exception.getReason());
                })
                .verify();
    }

    @Test
    void shouldAcceptValidBody() {
        TechnologyRequest validRequest = aTechnologyRequest().build();

        assertDoesNotThrow(() -> requestHelper.validate(validRequest));
    }

    @Test
    void shouldThrowExceptionWithViolationsWhenBodyIsInvalid() {
        TechnologyRequest invalidRequest = aTechnologyRequest().withName("").build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class, () -> requestHelper.validate(invalidRequest));

        assertEquals(1, exception.getConstraintViolations().size());
        ConstraintViolation<?> violation = exception.getConstraintViolations().iterator().next();
        assertEquals("name", violation.getPropertyPath().toString());
        assertEquals("Technology name is required", violation.getMessage());
    }

    @Test
    void shouldReturnMessageIdFromHeader() {
        MockServerRequest request = MockServerRequest.builder().header("x-message-id", MESSAGE_ID).build();

        assertEquals(MESSAGE_ID, requestHelper.getMessageId(request));
    }

    @Test
    void shouldGenerateMessageIdWhenHeaderIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        String messageId = requestHelper.getMessageId(request);

        assertDoesNotThrow(() -> UUID.fromString(messageId));
    }
}