package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyCapacityMapper;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacityRequestBuilder.aTechnologyCapacityRequest;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacityResponseBuilder.aTechnologyCapacityResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityHandlerTest {

    private static final TechnologyCapacitiesRequest VALID_REQUEST = new TechnologyCapacitiesRequest(List.of(
            aTechnologyCapacityRequest().build(),
            aTechnologyCapacityRequest().withTechnologyId(2L).build()));
    private static final List<TechnologyCapacity> NEW_RELATIONS = List.of(
            aTechnologyCapacity().withId(null).build(),
            aTechnologyCapacity().withId(null).withTechnologyId(2L).build());
    private static final List<TechnologyCapacityResponse> RELATIONS_RESPONSE = List.of(
            aTechnologyCapacityResponse().build(),
            aTechnologyCapacityResponse().withId(2L).withTechnologyId(2L).build());

    @Mock
    private TechnologyCapacityServicePort technologyCapacityServicePort;

    @Spy
    private TechnologyCapacityMapper technologyCapacityMapper = Mappers.getMapper(TechnologyCapacityMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private TechnologyCapacityHandler technologyCapacityHandler;

    @Test
    void shouldReturnCreatedWithRelationsInBody() {
        when(technologyCapacityServicePort.registerTechnologyCapacities(NEW_RELATIONS)).thenReturn(Flux.just(
                aTechnologyCapacity().build(),
                aTechnologyCapacity().withId(2L).withTechnologyId(2L).build()));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse<?> body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals("201", body.code());
                    assertEquals("Resource created successfully", body.message());
                    assertNotNull(body.date());
                    assertEquals(RELATIONS_RESPONSE, body.data());
                    assertNull(body.errors());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenRequestIsInvalid() {
        MockServerRequest request = createRequest(new TechnologyCapacitiesRequest(List.of()));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenATechnologyDoesNotExist() {
        when(technologyCapacityServicePort.registerTechnologyCapacities(NEW_RELATIONS))
                .thenReturn(Flux.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS,
                        "One or more technologies do not exist", "technologyId")));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();
    }

    @Test
    void shouldReturnConflictWhenRelationAlreadyExists() {
        when(technologyCapacityServicePort.registerTechnologyCapacities(NEW_RELATIONS))
                .thenReturn(Flux.error(new BusinessException(TechnicalMessage.ALREADY_EXISTS,
                        "Technology is already associated with the capacity", "technologyId")));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.CONFLICT))
                .verifyComplete();
    }

    @Test
    void shouldReturnInternalErrorWhenPersistenceFails() {
        when(technologyCapacityServicePort.registerTechnologyCapacities(NEW_RELATIONS))
                .thenReturn(Flux.error(new TechnicalException(
                        new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR)));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    private MockServerRequest createRequest(TechnologyCapacitiesRequest body) {
        return MockServerRequest.builder().body(Mono.just(body));
    }
}