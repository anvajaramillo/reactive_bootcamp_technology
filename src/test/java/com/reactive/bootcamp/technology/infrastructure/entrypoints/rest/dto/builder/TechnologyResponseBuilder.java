package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyResponse;

public class TechnologyResponseBuilder {

    private Long id = 1L;
    private String name = "Java";
    private String description = "Programming language";

    public static TechnologyResponseBuilder aTechnologyResponse() {
        return new TechnologyResponseBuilder();
    }

    public TechnologyResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyResponseBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TechnologyResponse build() {
        return new TechnologyResponse(id, name, description);
    }
}
