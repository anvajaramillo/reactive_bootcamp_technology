package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;

public class TechnologyRequestBuilder {

    private String name = "Java";
    private String description = "Programming language";

    public static TechnologyRequestBuilder aTechnologyRequest() {
        return new TechnologyRequestBuilder();
    }

    public TechnologyRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyRequestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TechnologyRequest build() {
        return new TechnologyRequest(name, description);
    }
}
