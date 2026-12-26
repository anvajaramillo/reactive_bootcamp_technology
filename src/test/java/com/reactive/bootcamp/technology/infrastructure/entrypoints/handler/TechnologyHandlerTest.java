package com.reactive.bootcamp.technology.infrastructure.entrypoints.handler;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.TechnologyHandler;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyMapper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.dto.builder.TechnologyResponseBuilder.aTechnologyResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyHandlerTest {

    private static final TechnologyRequest VALID_REQUEST = aTechnologyRequest().build();
    private static final Technology NEW_TECHNOLOGY = aTechnology().withId(null).build();
    private static final Technology SAVED_TECHNOLOGY = aTechnology().build();
    private static final TechnologyResponse TECHNOLOGY_RESPONSE = aTechnologyResponse().build();

    @Mock
    private TechnologyServicePort technologyServicePort;

    @Spy
    private TechnologyMapper technologyMapper = Mappers.getMapper(TechnologyMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private TechnologyHandler technologyHandler;

    @Test
    void shouldReturnCreatedWithTechnologyInBody() {
        when(technologyServicePort.registerTechnology(NEW_TECHNOLOGY)).thenReturn(Mono.just(SAVED_TECHNOLOGY));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse<?> body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals("201", body.code());
                    assertEquals("Resource created successfully", body.message());
                    assertNotNull(body.date());
                    assertEquals(TECHNOLOGY_RESPONSE, body.data());
                    assertNull(body.errors());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreInvalid() {
        MockServerRequest request = createRequest(Mono.just(aTechnologyRequest().withName("").build()));

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyCannotBeRead() {
        MockServerRequest request = createRequest(
                Mono.error(new ServerWebInputException("Failed to read HTTP message")));

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsMissing() {
        MockServerRequest request = createRequest(Mono.empty());

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyServicePort);
    }

    @Test
    void shouldReturnConflictWhenNameAlreadyExists() {
        when(technologyServicePort.registerTechnology(NEW_TECHNOLOGY))
                .thenReturn(Mono.error(new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, "Technology name already exists", "name")));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.CONFLICT))
                .verifyComplete();
    }

    @Test
    void shouldReturnInternalErrorWhenPersistenceFails() {
        when(technologyServicePort.registerTechnology(NEW_TECHNOLOGY))
                .thenReturn(Mono.error(new TechnicalException(
                        new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR)));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(technologyHandler.registerTechnology(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    private MockServerRequest createRequest(Mono<TechnologyRequest> body) {
        return MockServerRequest.builder().body(body);
    }
}