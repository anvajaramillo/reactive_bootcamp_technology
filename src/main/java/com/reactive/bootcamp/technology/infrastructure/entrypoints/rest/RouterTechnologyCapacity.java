package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.CapacityTechnologiesResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.TechnologyCapacityHandler;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterTechnologyCapacity {

    private static final String TECHNOLOGY_CAPACITIES_PATH = "/technologies/capacities";

    @Bean
    @RouterOperations({
            @RouterOperation(path = TECHNOLOGY_CAPACITIES_PATH, method = RequestMethod.POST, operation = @Operation(
                    operationId = "registerTechnologyCapacities",
                    summary = "Associate technologies with capacities",
                    tags = "Technologies",
                    parameters = @Parameter(
                            in = ParameterIn.HEADER,
                            name = "x-message-id",
                            description = "Request identifier. Generated when it is not sent"),
                    requestBody = @RequestBody(
                            required = true,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = TechnologyCapacitiesRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Technologies associated with the capacities",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            array = @ArraySchema(schema = @Schema(
                                                    implementation = TechnologyCapacityResponse.class)))),
                            @ApiResponse(responseCode = "400", description = "Invalid request or technologies that do not exist",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "409", description = "Technology is already associated with the capacity",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = TECHNOLOGY_CAPACITIES_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "getTechnologiesByCapacityIds",
                    summary = "Get the technologies of each capacity",
                    tags = "Technologies",
                    parameters = {
                            @Parameter(
                                    in = ParameterIn.HEADER,
                                    name = "x-message-id",
                                    description = "Request identifier. Generated when it is not sent"),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "capacityIds",
                                    required = true,
                                    explode = Explode.FALSE,
                                    description = "Capacity ids separated by commas",
                                    array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
                    },
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Technologies grouped by capacity",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            array = @ArraySchema(schema = @Schema(
                                                    implementation = CapacityTechnologiesResponse.class)))),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = TECHNOLOGY_CAPACITIES_PATH, method = RequestMethod.DELETE, operation = @Operation(
                    operationId = "deleteTechnologiesByCapacityIds",
                    summary = "Delete the technologies used only by the given capacities",
                    tags = "Technologies",
                    parameters = {
                            @Parameter(
                                    in = ParameterIn.HEADER,
                                    name = "x-message-id",
                                    description = "Request identifier. Generated when it is not sent"),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "capacityIds",
                                    required = true,
                                    explode = Explode.FALSE,
                                    description = "Capacity ids separated by commas",
                                    array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
                    },
                    responses = {
                            @ApiResponse(responseCode = "204", description = "Technologies deleted", content = @Content),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    }))
    })
    public RouterFunction<ServerResponse> technologyCapacityRouterFunction(
            TechnologyCapacityHandler technologyCapacityHandler) {
        return route(POST(TECHNOLOGY_CAPACITIES_PATH), technologyCapacityHandler::registerTechnologyCapacities)
                .andRoute(GET(TECHNOLOGY_CAPACITIES_PATH), technologyCapacityHandler::getTechnologiesByCapacityIds)
                .andRoute(DELETE(TECHNOLOGY_CAPACITIES_PATH), technologyCapacityHandler::deleteTechnologiesByCapacityIds);
    }
}