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

import java.util.Set;
import java.util.UUID;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestHelperTest {

    private static final String MESSAGE_ID = "test-001";
    private static final String IDS_PARAM = "ids";
    private static final TechnologyRequest VALID_REQUEST = aTechnologyRequest().build();
    private static final TechnologyRequest INVALID_REQUEST = aTechnologyRequest().withName("").build();

    private final RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void shouldAcceptValidBody() {
        assertDoesNotThrow(() -> requestHelper.validate(VALID_REQUEST));
    }

    @Test
    void shouldThrowExceptionWithViolationsWhenBodyIsInvalid() {
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class, () -> requestHelper.validate(INVALID_REQUEST));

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

    @Test
    void shouldReturnBodyWhenItIsValid() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(VALID_REQUEST));

        StepVerifier.create(requestHelper.getValidBody(request, TechnologyRequest.class))
                .expectNext(VALID_REQUEST)
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenBodyIsInvalid() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(INVALID_REQUEST));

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
    void shouldReturnIdsFromQueryParam() {
        MockServerRequest request = MockServerRequest.builder().queryParam(IDS_PARAM, "1,2,3").build();

        assertEquals(Set.of(1L, 2L, 3L), requestHelper.getQueryIds(request, IDS_PARAM));
    }

    @Test
    void shouldReturnEmptyIdsWhenQueryParamIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        assertEquals(Set.of(), requestHelper.getQueryIds(request, IDS_PARAM));
    }
}
