package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacityResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler.TechnologyCapacityHandler;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterTechnologyCapacity {

    private static final String TECHNOLOGY_CAPACITIES_PATH = "/technologies/capacities";

    @Bean
    @RouterOperation(operation = @Operation(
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
                                    schemaProperties = {
                                            @SchemaProperty(name = "code", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "message", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "identifier", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "date", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "data",
                                                    array = @ArraySchema(schema = @Schema(
                                                            implementation = TechnologyCapacityResponse.class)))
                                    })),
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
            }))
    public RouterFunction<ServerResponse> technologyCapacityRouterFunction(
            TechnologyCapacityHandler technologyCapacityHandler) {
        return route(POST(TECHNOLOGY_CAPACITIES_PATH), technologyCapacityHandler::registerTechnologyCapacities);
    }
}