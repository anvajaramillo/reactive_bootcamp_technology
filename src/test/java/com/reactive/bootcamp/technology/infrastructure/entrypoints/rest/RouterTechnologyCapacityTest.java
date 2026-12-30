package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.technology.domain.model.TechnologyCapacity;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.TechnologyCapacityHandler;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyCapacityMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.reactive.bootcamp.technology.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyCapacityBuilder.aTechnologyCapacity;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacitiesRequestBuilder.aTechnologyCapacitiesRequest;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyCapacityRequestBuilder.aTechnologyCapacityRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterTechnologyCapacityTest {

    private static final String TECHNOLOGY_CAPACITIES_PATH = "/technologies/capacities";
    private static final String CAPACITIES_REQUIRED = "Technology capacities are required";
    private static final String CAPACITY_NOT_NULL = "Technology capacity must not be null";
    private static final String TECHNOLOGY_ID_REQUIRED = "Technology id is required";
    private static final String CAPACITY_ID_REQUIRED = "Capacity id is required";
    private static final TechnologyCapacityRequest VALID_RELATION = aTechnologyCapacityRequest().build();
    private static final TechnologyCapacityRequest RELATION_WITHOUT_TECHNOLOGY =
            aTechnologyCapacityRequest().withTechnologyId(null).build();
    private static final TechnologyCapacity SAVED_RELATION = aTechnologyCapacity().build();
    private static final Set<Long> CAPACITY_IDS = Set.of(1L, 2L);
    private static final CapacityTechnologies CAPACITY_TECHNOLOGIES = aCapacityTechnologies().build();

    private static final String CAPACITY_IDS_REQUIRED = "Capacity ids are required";
    private static final String INVALID_IDS = "400 BAD_REQUEST \"Ids must be numbers separated by commas\"";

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
    void shouldReturnCreatedWhenRequestIsValid() {
        when(technologyCapacityServicePort.registerTechnologyCapacities(anyList()))
                .thenReturn(Flux.just(SAVED_RELATION));

        postTechnologyCapacities(List.of(VALID_RELATION))
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].technologyId").isEqualTo(1)
                .jsonPath("$[0].capacityId").isEqualTo(1);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenRequestIsInvalid(String scenario, List<TechnologyCapacityRequest> relations,
                                                    String param, String message) {
        postTechnologyCapacities(relations)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenBothIdsAreNull() {
        postTechnologyCapacities(List.of(
                aTechnologyCapacityRequest().withTechnologyId(null).withCapacityId(null).build()))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.param == 'technologyCapacities[0].technologyId')].message")
                .isEqualTo(TECHNOLOGY_ID_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'technologyCapacities[0].capacityId')].message")
                .isEqualTo(CAPACITY_ID_REQUIRED);

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnOkWhenCapacityIdsAreValid() {
        when(technologyCapacityServicePort.getTechnologiesByCapacityIds(CAPACITY_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES));

        getTechnologiesByCapacityIds("?capacityIds=1,2")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].capacityId").isEqualTo(1)
                .jsonPath("$[0].technologies.length()").isEqualTo(1)
                .jsonPath("$[0].technologies[0].id").isEqualTo(1)
                .jsonPath("$[0].technologies[0].name").isEqualTo("Java");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCapacityIds")
    void shouldReturnBadRequestWhenCapacityIdsAreInvalid(String scenario, String query, String message) {
        getTechnologiesByCapacityIds(query)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(technologyCapacityServicePort);
    }

    @Test
    void shouldReturnNoContentWhenTechnologiesAreDeleted() {
        when(technologyCapacityServicePort.deleteTechnologiesByCapacityIds(CAPACITY_IDS)).thenReturn(Mono.empty());

        deleteTechnologiesByCapacityIds("?capacityIds=1,2")
                .expectStatus().isNoContent()
                .expectHeader().exists("x-message-id")
                .expectBody().isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCapacityIds")
    void shouldReturnBadRequestWhenCapacityIdsToDeleteAreInvalid(String scenario, String query, String message) {
        deleteTechnologiesByCapacityIds(query)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(technologyCapacityServicePort);
    }

    private static Stream<Arguments> invalidCapacityIds() {
        return Stream.of(
                arguments("missing param", "", CAPACITY_IDS_REQUIRED),
                arguments("only a comma", "?capacityIds=,", CAPACITY_IDS_REQUIRED),
                arguments("empty param", "?capacityIds=", INVALID_IDS),
                arguments("not numeric id", "?capacityIds=1,abc", INVALID_IDS));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                arguments("null list", null, "technologyCapacities", CAPACITIES_REQUIRED),
                arguments("empty list", List.of(), "technologyCapacities", CAPACITIES_REQUIRED),
                arguments("null relation", Collections.singletonList(null),
                        "technologyCapacities[0].<list element>", CAPACITY_NOT_NULL),
                arguments("null technology id",
                        List.of(RELATION_WITHOUT_TECHNOLOGY),
                        "technologyCapacities[0].technologyId", TECHNOLOGY_ID_REQUIRED),
                arguments("null capacity id",
                        List.of(aTechnologyCapacityRequest().withCapacityId(null).build()),
                        "technologyCapacities[0].capacityId", CAPACITY_ID_REQUIRED),
                arguments("invalid second relation",
                        List.of(VALID_RELATION, RELATION_WITHOUT_TECHNOLOGY),
                        "technologyCapacities[1].technologyId", TECHNOLOGY_ID_REQUIRED));
    }

    private WebTestClient.ResponseSpec postTechnologyCapacities(List<TechnologyCapacityRequest> relations) {
        return createClient()
                .post()
                .uri(TECHNOLOGY_CAPACITIES_PATH)
                .bodyValue(aTechnologyCapacitiesRequest().withTechnologyCapacities(relations).build())
                .exchange();
    }

    private WebTestClient.ResponseSpec getTechnologiesByCapacityIds(String query) {
        return createClient()
                .get()
                .uri(TECHNOLOGY_CAPACITIES_PATH + query)
                .exchange();
    }

    private WebTestClient createClient() {
        return WebTestClient.bindToRouterFunction(
                        new RouterTechnologyCapacity().technologyCapacityRouterFunction(technologyCapacityHandler))
                .build();
    }

    private WebTestClient.ResponseSpec deleteTechnologiesByCapacityIds(String query) {
        return createClient()
                .delete()
                .uri(TECHNOLOGY_CAPACITIES_PATH + query)
                .exchange();
    }
}
