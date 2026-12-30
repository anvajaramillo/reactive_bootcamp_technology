package com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.factory;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.APIResponse;
import com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.util.ErrorDTO;
import lombok.experimental.UtilityClass;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static com.reactive.bootcamp.technology.infrastructure.entrypoints.rest.constant.EntryPointConstants.X_MESSAGE_ID;

@UtilityClass
public class ResponseFactory {

    public static <T> Mono<ServerResponse> buildSuccessResponse(TechnicalMessage message, String messageId, T data) {
        return ServerResponse.status(message.getCode())
                .header(X_MESSAGE_ID, messageId)
                .bodyValue(data);
    }

    public static Mono<ServerResponse> buildErrorResponse(TechnicalMessage error, String messageId,
                                                          List<ErrorDTO> errors) {
        return buildResponse(error, messageId, errors);
    }

    private static Mono<ServerResponse> buildResponse(TechnicalMessage message, String messageId,
                                                          List<ErrorDTO> errors) {
        return ServerResponse.status(message.getCode())
                .bodyValue(APIResponse.builder()
                        .message(message.getMessage())
                        .identifier(messageId)
                        .date(Instant.now().toString())
                        .errors(errors)
                        .build());
    }

    public static Mono<ServerResponse> buildEmptyResponse(TechnicalMessage message, String messageId) {
        return ServerResponse.status(message.getCode())
                .header(X_MESSAGE_ID, messageId)
                .build();
    }
}
