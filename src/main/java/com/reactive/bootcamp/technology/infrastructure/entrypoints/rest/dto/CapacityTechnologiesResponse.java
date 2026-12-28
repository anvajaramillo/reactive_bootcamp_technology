package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CapacityTechnologiesResponse(Long capacityId, List<TechnologyResponse> technologies) {
}
