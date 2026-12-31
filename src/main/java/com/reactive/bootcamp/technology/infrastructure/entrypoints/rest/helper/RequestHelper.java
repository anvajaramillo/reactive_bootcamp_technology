package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.helper;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.constant.EntryPointConstants.X_MESSAGE_ID;

@Log4j2
@Component
@RequiredArgsConstructor
public class RequestHelper {

    private static final String BODY_REQUIRED = "Request body is required";
    private static final String INVALID_IDS = "Ids must be numbers separated by commas";

    private final Validator validator;

    public <T> Mono<T> getValidBody(ServerRequest request, Class<T> bodyClass) {
        return request.bodyToMono(bodyClass)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException(BODY_REQUIRED)))
                .doOnNext(this::validate);
    }

    public <T> void validate(T body) {
        Set<ConstraintViolation<T>> violations = validator.validate(body);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    public String getMessageId(ServerRequest request) {
        String messageId = request.headers().firstHeader(X_MESSAGE_ID);
        return messageId != null ? messageId : UUID.randomUUID().toString();
    }

    public Set<Long> getQueryIds(ServerRequest request, String param) {
        try {
            return request.queryParam(param).stream()
                    .flatMap(value -> Arrays.stream(value.split(",")))
                    .map(Long::valueOf)
                    .collect(Collectors.toSet());
        } catch (NumberFormatException ex) {
            log.error(ex);
            throw new ServerWebInputException(INVALID_IDS);
        }
    }
}