package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.ErrorDTO;
import lombok.experimental.UtilityClass;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@UtilityClass
public class ResponseFactory {

    public static <T> Mono<ServerResponse> buildSuccessResponse(TechnicalMessage message, String messageId, T data) {
        return buildResponse(message, messageId, data, null);
    }

    public static Mono<ServerResponse> buildErrorResponse(TechnicalMessage error, String messageId,
                                                          List<ErrorDTO> errors) {
        return buildResponse(error, messageId, null, errors);
    }

    private static <T> Mono<ServerResponse> buildResponse(TechnicalMessage message, String messageId,
                                                          T data, List<ErrorDTO> errors) {
        return ServerResponse.status(Integer.parseInt(message.getCode()))
                .bodyValue(APIResponse.<T>builder()
                        .code(message.getCode())
                        .message(message.getMessage())
                        .identifier(messageId)
                        .date(Instant.now().toString())
                        .data(data)
                        .errors(errors)
                        .build());
    }
}
