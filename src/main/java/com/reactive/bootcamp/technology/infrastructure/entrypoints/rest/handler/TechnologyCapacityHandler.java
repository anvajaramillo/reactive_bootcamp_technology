package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.technology.domain.api.TechnologyCapacityServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.CapacityIdsRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyCapacityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TechnologyCapacityHandler {

    private static final String CAPACITY_IDS_PARAM = "capacityIds";

    private final TechnologyCapacityServicePort technologyCapacityServicePort;
    private final TechnologyCapacityMapper technologyCapacityMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerTechnologyCapacities(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBody(request, TechnologyCapacitiesRequest.class)
                .map(body -> technologyCapacityMapper.toModels(body.technologyCapacities()))
                .flatMapMany(technologyCapacityServicePort::registerTechnologyCapacities)
                .map(technologyCapacityMapper::toResponse)
                .collectList()
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.CREATED, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    public Mono<ServerResponse> getTechnologiesByCapacityIds(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return Mono.fromCallable(() -> new CapacityIdsRequest(
                        requestHelper.getQueryIds(request, CAPACITY_IDS_PARAM)))
                .doOnNext(requestHelper::validate)
                .flatMapMany(idsRequest -> technologyCapacityServicePort.getTechnologiesByCapacityIds(
                        idsRequest.capacityIds()))
                .map(technologyCapacityMapper::toResponse)
                .collectList()
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.OK, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    public Mono<ServerResponse> deleteTechnologiesByCapacityIds(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return Mono.fromCallable(() -> new CapacityIdsRequest(
                        requestHelper.getQueryIds(request, CAPACITY_IDS_PARAM)))
                .doOnNext(requestHelper::validate)
                .flatMap(idsRequest -> technologyCapacityServicePort.deleteTechnologiesByCapacityIds(
                        idsRequest.capacityIds()))
                .then(Mono.defer(() -> ResponseFactory.buildEmptyResponse(
                        TechnicalMessage.NO_CONTENT, messageId)))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}