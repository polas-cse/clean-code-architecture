package com.clean.code.architecture.common.exception;

import com.clean.code.architecture.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Reactive global exception handler.
 * Never leaks stack traces. Always returns structured JSON.
 * @Order(-2) runs before Spring's default error handler.
 */
@Slf4j
@Order(-2)
@Configuration
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status;
        String errorCode;
        String message;
        Map<String, String> fieldErrors = null;

        if (ex instanceof AppException appEx) {
            status = appEx.getHttpStatus();
            errorCode = appEx.getErrorCode().getCode();
            message = appEx.getMessage();
            log.warn("AppException [{}]: {}", errorCode, message);

        } else if (ex instanceof WebExchangeBindException bindEx) {
            status = HttpStatus.BAD_REQUEST;
            errorCode = ErrorCode.VALIDATION_FAILED.getCode();
            message = "Validation failed";
            fieldErrors = new HashMap<>();
            for (FieldError fe : bindEx.getBindingResult().getFieldErrors()) {
                fieldErrors.put(fe.getField(), fe.getDefaultMessage());
            }
            log.warn("Validation failed: {}", fieldErrors);

        } else if (ex instanceof AuthenticationException) {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = ErrorCode.TOKEN_INVALID.getCode();
            message = "Authentication required";

        } else if (ex instanceof AccessDeniedException) {
            status = HttpStatus.FORBIDDEN;
            errorCode = ErrorCode.INSUFFICIENT_PERMISSIONS.getCode();
            message = "Access denied";

        } else if (ex instanceof ResponseStatusException rse) {
            status = (HttpStatus) rse.getStatusCode();
            errorCode = "HTTP_" + status.value();
            message = rse.getReason() != null ? rse.getReason() : status.getReasonPhrase();

        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorCode = ErrorCode.INTERNAL_SERVER_ERROR.getCode();
            message = "An unexpected error occurred";
            log.error("Unhandled exception on [{}]: ", exchange.getRequest().getPath(), ex);
        }

        return writeResponse(exchange, status, errorCode, message, fieldErrors);
    }

    private Mono<Void> writeResponse(ServerWebExchange exchange, HttpStatus status,
            String errorCode, String message, Map<String, String> fieldErrors) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().add("X-Content-Type-Options", "nosniff");

        var body = ApiResponse.error(errorCode, message, fieldErrors,
                exchange.getRequest().getPath().value());
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(body);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("Failed to serialize error response", e);
            DataBuffer buffer = exchange.getResponse().bufferFactory()
                    .wrap("{\"error\":\"Internal error\"}".getBytes(StandardCharsets.UTF_8));
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}
