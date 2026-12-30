package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.ErrorDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.EntityResponse;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.constant.EntryPointConstants.X_MESSAGE_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResponseFactoryTest {

    private static final String MESSAGE_ID = "test-001";

    @Test
    void shouldBuildSuccessResponseWithData() {
        String data = "response data";

        StepVerifier.create(ResponseFactory.buildSuccessResponse(TechnicalMessage.CREATED, MESSAGE_ID, data))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals(MESSAGE_ID, response.headers().getFirst(X_MESSAGE_ID));
                    assertEquals(data, entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldBuildErrorResponseWithErrors() {
        List<ErrorDTO> errors = List.of(new ErrorDTO(400, "name", "Technology name is required"));

        StepVerifier.create(ResponseFactory.buildErrorResponse(
                        TechnicalMessage.INVALID_PARAMETERS, MESSAGE_ID, errors))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(HttpStatus.BAD_REQUEST, response.statusCode());
                    assertEquals("Bad Parameters, please verify data", body.message());
                    assertEquals(MESSAGE_ID, body.identifier());
                    assertNotNull(body.date());
                    assertEquals(errors, body.errors());
                })
                .verifyComplete();
    }

    @Test
    void shouldBuildErrorResponseWithoutErrors() {
        StepVerifier.create(ResponseFactory.buildErrorResponse(TechnicalMessage.INTERNAL_ERROR, MESSAGE_ID, null))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.statusCode());
                    assertEquals("Something went wrong, please try again", body.message());
                    assertEquals(MESSAGE_ID, body.identifier());
                    assertNotNull(body.date());
                    assertNull(body.errors());
                })
                .verifyComplete();
    }

    @Test
    void shouldBuildEmptyResponseWithoutBody() {
        StepVerifier.create(ResponseFactory.buildEmptyResponse(TechnicalMessage.NO_CONTENT, MESSAGE_ID))
                .assertNext(response -> {
                    assertEquals(HttpStatus.NO_CONTENT, response.statusCode());
                    assertEquals(MESSAGE_ID, response.headers().getFirst(X_MESSAGE_ID));
                    assertFalse(response instanceof EntityResponse<?>);
                })
                .verifyComplete();
    }
}
