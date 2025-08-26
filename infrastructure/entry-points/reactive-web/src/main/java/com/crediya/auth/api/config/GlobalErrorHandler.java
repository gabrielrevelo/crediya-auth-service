package com.crediya.auth.api.config;

import com.crediya.auth.api.dto.ApiResponse;
import com.crediya.auth.model.common.exception.BusinessException;
import com.crediya.auth.model.common.exception.ValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@Order(-2)
public class GlobalErrorHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        log.error("Error in global handler: {} - {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);
        
        ApiResponse<Object> response;
        HttpStatus status;

        if (ex instanceof ValidationException) {
            response = ApiResponse.error(ex.getMessage());
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof BusinessException) {
            response = ApiResponse.error(ex.getMessage());
            status = HttpStatus.CONFLICT;
        } else if (ex instanceof IllegalArgumentException) {
            response = ApiResponse.error("Invalid request data");
            status = HttpStatus.BAD_REQUEST;
        } else {
            response = ApiResponse.error("Internal server error");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        return exchange.getResponse().writeWith(
            Mono.fromCallable(() -> objectMapper.writeValueAsBytes(response))
                .onErrorReturn("{\"success\":false,\"error\":\"Unexpected error\"}".getBytes())
                .map(bytes -> exchange.getResponse().bufferFactory().wrap(bytes))
        );
    }
}
