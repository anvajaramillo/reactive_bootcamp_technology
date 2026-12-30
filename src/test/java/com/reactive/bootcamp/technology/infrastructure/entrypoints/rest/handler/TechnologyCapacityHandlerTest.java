package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.CapacityTechnologiesResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyCapacityMapper;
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
import java.util.Set;

import static com.reactive.bootcamp.technology.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.CapacityTechnologiesResponseBuilder.aCapacityTechnologiesResponse;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacitiesRequestBuilder.aTechnologyCapacitiesRequest;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacityRequestBuilder.aTechnologyCapacityRequest;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacityResponseBuilder.aTechnologyCapacityResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyCapacityHandlerTest {

    private static final TechnologyCapacitiesRequest VALID_REQUEST = aTechnologyCapacitiesRequest()
            .withTechnologyCapacities(List.of(
                    aTechnologyCapacityRequest().build(),
                    aTechnologyCapacityRequest().withTechnologyId(2L).build()))
            .build();
    private static final TechnologyCapacitiesRequest EMPTY_REQUEST = aTechnologyCapacitiesRequest()
            .withTechnologyCapacities(List.of())
            .build();
    private static final List<TechnologyCapacity> NEW_RELATIONS = List.of(
            aTechnologyCapacity().withId(null).build(),
            aTechnologyCapacity().withId(null).withTechnologyId(2L).build());
    private static final List<TechnologyCapacity> SAVED_RELATIONS = List.of(
            aTechnologyCapacity().build(),
            aTechnologyCapacity().withId(2L).withTechnologyId(2L).build());
    private static final List<TechnologyCapacityResponse> RELATIONS_RESPONSE = List.of(
            aTechnologyCapacityResponse().build(),
            aTechnologyCapacityResponse().withId(2L).withTechnologyId(2L).build());

    private static final Set<Long> CAPACITY_IDS = Set.of(1L, 2L);
    private static final CapacityTechnologies CAPACITY_TECHNOLOGIES = aCapacityTechnologies().build();
    private static final CapacityTechnologiesResponse CAPACITY_TECHNOLOGIES_RESPONSE =
            aCapacityTechnologiesResponse().build();
    private static final TechnicalException DATABASE_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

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
        when(technologyCapacityServicePort.registerTechnologyCapacities(NEW_RELATIONS))
                .thenReturn(Flux.fromIterable(SAVED_RELATIONS));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals(RELATIONS_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenRequestIsInvalid() {
        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(EMPTY_REQUEST)))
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
                .thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityHandler.registerTechnologyCapacities(createRequest(VALID_REQUEST)))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    @Test
    void shouldReturnOkWithTechnologiesInBody() {
        when(technologyCapacityServicePort.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES));

        StepVerifier.create(technologyCapacityHandler.getTechnologiesByCapacityIds(createIdsRequest("1,2")))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(List.of(CAPACITY_TECHNOLOGIES_RESPONSE), entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnOkWithEmptyDataWhenCapacitiesHaveNoTechnologies() {
        when(technologyCapacityServicePort.getTechnologiesByCapacityIds(CAPACITY_IDS)).thenReturn(Flux.empty());

        StepVerifier.create(technologyCapacityHandler.getTechnologiesByCapacityIds(createIdsRequest("1,2")))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(List.of(), entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldIgnoreRepeatedCapacityIds() {
        when(technologyCapacityServicePort.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES));

        StepVerifier.create(technologyCapacityHandler.getTechnologiesByCapacityIds(createIdsRequest("1,2,2")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.OK))
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenCapacityIdsAreNotNumbers() {
        StepVerifier.create(technologyCapacityHandler.getTechnologiesByCapacityIds(createIdsRequest("1,abc")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenQueryFails() {
        when(technologyCapacityServicePort.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityHandler.getTechnologiesByCapacityIds(createIdsRequest("1,2")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    @Test
    void shouldReturnNoContentWhenTechnologiesAreDeleted() {
        when(technologyCapacityServicePort.deleteTechnologiesByCapacityIds(CAPACITY_IDS)).thenReturn(Mono.empty());

        StepVerifier.create(technologyCapacityHandler.deleteTechnologiesByCapacityIds(createIdsRequest("1,2")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.NO_CONTENT))
                .verifyComplete();

        verify(technologyCapacityServicePort, times(1)).deleteTechnologiesByCapacityIds(CAPACITY_IDS);
    }

    @Test
    void shouldReturnBadRequestWhenCapacityIdsToDeleteAreNotNumbers() {
        StepVerifier.create(technologyCapacityHandler.deleteTechnologiesByCapacityIds(createIdsRequest("1,abc")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenDeleteFails() {
        when(technologyCapacityServicePort.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(technologyCapacityHandler.deleteTechnologiesByCapacityIds(createIdsRequest("1,2")))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    private MockServerRequest createIdsRequest(String capacityIds) {
        return MockServerRequest.builder().queryParam("capacityIds", capacityIds).build();
    }

    private MockServerRequest createRequest(TechnologyCapacitiesRequest body) {
        return MockServerRequest.builder().body(Mono.just(body));
    }
}
