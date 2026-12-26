package com.reactive.bootcamp.technology.domain.model.builder;

import com.reactive.bootcamp.technology.domain.model.Technology;

public class TechnologyBuilder {

    private Long id = 1L;
    private String name = "Java";
    private String description = "Programming language";

    public static TechnologyBuilder aTechnology() {
        return new TechnologyBuilder();
    }

    public TechnologyBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public Technology build() {
        return new Technology(id, name, description);
    }
}
