package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Technology API",
        version = "1.0.0",
        description = "Manages the technologies used by the bootcamp capabilities"))
public class OpenApiConfig {
}
