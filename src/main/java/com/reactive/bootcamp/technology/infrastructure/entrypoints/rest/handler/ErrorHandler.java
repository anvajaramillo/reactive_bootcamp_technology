package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.domain.exceptions.BusinessException;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.ErrorDTO;
import jakarta.validation.ConstraintViolationException;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@UtilityClass
public class ErrorHandler {

    public static Mono<ServerResponse> handle(Throwable error, String messageId) {
        return switch (error) {
            case ConstraintViolationException ex -> ResponseFactory.buildErrorResponse(
                    TechnicalMessage.INVALID_PARAMETERS, messageId, toErrors(ex));
            case BusinessException ex -> ResponseFactory.buildErrorResponse(
                    ex.getTechnicalMessage(), messageId, toErrors(ex));
            case ResponseStatusException ex -> ResponseFactory.buildErrorResponse(
                    TechnicalMessage.INVALID_PARAMETERS, messageId, toErrors(ex));
            default -> {
                log.error("Unexpected error for messageId: {}", messageId, error);
                yield ResponseFactory.buildErrorResponse(TechnicalMessage.INTERNAL_ERROR, messageId, null);
            }
        };
    }

    private static List<ErrorDTO> toErrors(ConstraintViolationException exception) {
        return exception.getConstraintViolations().stream()
                .map(violation -> new ErrorDTO(
                        TechnicalMessage.INVALID_PARAMETERS.getCode(),
                        violation.getPropertyPath().toString(),
                        violation.getMessage()))
                .toList();
    }

    private static List<ErrorDTO> toErrors(BusinessException exception) {
        return List.of(new ErrorDTO(
                exception.getTechnicalMessage().getCode(),
                exception.getParam(),
                exception.getMessage()));
    }

    private static List<ErrorDTO> toErrors(ResponseStatusException exception) {
        return List.of(new ErrorDTO(
                TechnicalMessage.INVALID_PARAMETERS.getCode(),
                null,
                exception.getMessage()));
    }
}
