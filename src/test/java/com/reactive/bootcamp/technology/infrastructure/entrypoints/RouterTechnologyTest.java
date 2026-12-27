package com.reactive.bootcamp.technology.infrastructure.entrypoints;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.model.Technology;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.RouterTechnology;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.TechnologyHandler;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyMapper;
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
import reactor.core.publisher.Mono;

import java.util.stream.Stream;

import static com.reactive.bootcamp.technology.domain.model.builder.TechnologyBuilder.aTechnology;
import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterTechnologyTest {

    private static final String TECHNOLOGIES_PATH = "/technologies";
    private static final String NAME_REQUIRED = "Technology name is required";
    private static final String NAME_TOO_LONG = "Technology name must not exceed 50 characters";
    private static final String DESCRIPTION_REQUIRED = "Technology description is required";
    private static final String DESCRIPTION_TOO_LONG = "Technology description must not exceed 90 characters";
    private static final Technology SAVED_TECHNOLOGY = aTechnology().build();

    @Mock
    private TechnologyServicePort technologyServicePort;

    @Spy
    private TechnologyMapper technologyMapper = Mappers.getMapper(TechnologyMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private TechnologyHandler technologyHandler;

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRequests")
    void shouldReturnCreatedWhenRequestIsValid(String scenario, TechnologyRequest request) {
        when(technologyServicePort.registerTechnology(any(Technology.class)))
                .thenReturn(Mono.just(SAVED_TECHNOLOGY));

        postTechnology(request)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.name").isEqualTo("Java")
                .jsonPath("$.data.description").isEqualTo("Programming language")
                .jsonPath("$.errors").doesNotExist();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenFieldIsInvalid(String scenario, TechnologyRequest request,
                                                  String param, String message) {
        postTechnology(request)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.data").doesNotExist();

        verifyNoInteractions(technologyServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenBothFieldsAreInvalid() {
        postTechnology(aTechnologyRequest().withName(null).withDescription(null).build())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.param == 'name')].message").isEqualTo(NAME_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'description')].message").isEqualTo(DESCRIPTION_REQUIRED);

        verifyNoInteractions(technologyServicePort);
    }

    private static Stream<Arguments> validRequests() {
        return Stream.of(
                arguments("name and description within the limits", aTechnologyRequest().build()),
                arguments("name with 50 characters", aTechnologyRequest().withName("a".repeat(50)).build()),
                arguments("description with 90 characters",
                        aTechnologyRequest().withDescription("a".repeat(90)).build()));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                arguments("null name", aTechnologyRequest().withName(null).build(), "name", NAME_REQUIRED),
                arguments("empty name", aTechnologyRequest().withName("").build(), "name", NAME_REQUIRED),
                arguments("blank name", aTechnologyRequest().withName("   ").build(), "name", NAME_REQUIRED),
                arguments("name with 51 characters",
                        aTechnologyRequest().withName("a".repeat(51)).build(), "name", NAME_TOO_LONG),
                arguments("null description",
                        aTechnologyRequest().withDescription(null).build(), "description", DESCRIPTION_REQUIRED),
                arguments("empty description",
                        aTechnologyRequest().withDescription("").build(), "description", DESCRIPTION_REQUIRED),
                arguments("blank description",
                        aTechnologyRequest().withDescription("   ").build(), "description", DESCRIPTION_REQUIRED),
                arguments("description with 91 characters",
                        aTechnologyRequest().withDescription("a".repeat(91)).build(),
                        "description", DESCRIPTION_TOO_LONG));
    }

    private WebTestClient.ResponseSpec postTechnology(TechnologyRequest request) {
        return WebTestClient.bindToRouterFunction(new RouterTechnology().routerFunction(technologyHandler))
                .build()
                .post()
                .uri(TECHNOLOGIES_PATH)
                .bodyValue(request)
                .exchange();
    }
}