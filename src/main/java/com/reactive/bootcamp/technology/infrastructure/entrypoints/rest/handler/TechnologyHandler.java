package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.technology.domain.api.TechnologyServicePort;
import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.mapper.TechnologyMapper;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper.RequestHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.constant.EntryPointConstants.BODY_REQUIRED;

@Component
@RequiredArgsConstructor
public class TechnologyHandler {

    private final TechnologyServicePort technologyServicePort;
    private final TechnologyMapper technologyMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerTechnology(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return request.bodyToMono(TechnologyRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException(BODY_REQUIRED)))
                .doOnNext(requestHelper::validate)
                .map(technologyMapper::toModel)
                .flatMap(technologyServicePort::registerTechnology)
                .map(technologyMapper::toResponse)
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.CREATED, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}