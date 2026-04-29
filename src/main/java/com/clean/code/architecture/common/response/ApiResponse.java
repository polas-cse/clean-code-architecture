package com.clean.code.architecture.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Unified API response envelope for all endpoints.
 *
 * <pre>
 * Success:  { success: true,  data: {...},  timestamp: "..." }
 * Error:    { success: false, errorCode: "AUTH_001", message: "...", path: "..." }
 * </pre>
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String message;
    private final String errorCode;
    private final Map<String, String> fieldErrors;
    private final String path;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    // ==================== Factory methods ====================

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> error(String errorCode, String message, Map<String, String> fieldErrors, String path) {
        return ApiResponse.<T>builder()
                .success(false)
                .errorCode(errorCode)
                .message(message)
                .fieldErrors(fieldErrors)
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> message(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }
}
