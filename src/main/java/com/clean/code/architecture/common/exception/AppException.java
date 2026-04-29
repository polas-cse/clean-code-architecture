package com.clean.code.architecture.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base application exception.
 * All domain exceptions extend this — never throw raw RuntimeException.
 */
@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String detail;

    public AppException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.detail = null;
    }

    public AppException(ErrorCode errorCode, String detail) {
        super(detail != null ? detail : errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.detail = detail;
    }

    public AppException(ErrorCode errorCode, String detail, Throwable cause) {
        super(detail != null ? detail : errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
        this.detail = detail;
    }

    public HttpStatus getHttpStatus() {
        return errorCode.getHttpStatus();
    }

    // ==================== Convenience factory methods ====================

    public static AppException unauthorized() {
        return new AppException(ErrorCode.INVALID_CREDENTIALS);
    }

    public static AppException forbidden() {
        return new AppException(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }

    public static AppException notFound(String resource) {
        return new AppException(ErrorCode.USER_NOT_FOUND, resource + " not found");
    }

    public static AppException conflict(ErrorCode code) {
        return new AppException(code);
    }

    public static AppException rateLimitExceeded() {
        return new AppException(ErrorCode.RATE_LIMIT_EXCEEDED);
    }

    public static AppException suspiciousPayload() {
        return new AppException(ErrorCode.SUSPICIOUS_PAYLOAD);
    }

    public static AppException accountLocked() {
        return new AppException(ErrorCode.ACCOUNT_LOCKED);
    }
}
