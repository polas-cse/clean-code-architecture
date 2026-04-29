package com.clean.code.architecture.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Centralized error code registry.
 * Every API error has a unique code, HTTP status, and human-readable message.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ==================== AUTH ====================
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "AUTH_001", "Invalid username or password"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH_002", "Access token has expired"),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "AUTH_003", "Token is invalid or malformed"),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "AUTH_004", "Refresh token is invalid or revoked"),
    ACCOUNT_LOCKED(HttpStatus.LOCKED, "AUTH_005", "Account is temporarily locked due to failed login attempts"),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "AUTH_006", "Account has been disabled"),
    INSUFFICIENT_PERMISSIONS(HttpStatus.FORBIDDEN, "AUTH_007", "You do not have permission to access this resource"),

    // ==================== USER ====================
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_001", "User not found"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "USER_002", "Email address is already registered"),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "USER_003", "Username is already taken"),

    // ==================== VALIDATION ====================
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "VAL_001", "Request validation failed"),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "VAL_002", "Input contains invalid or unsafe characters"),

    // ==================== SECURITY ====================
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "SEC_001", "Too many requests. Please slow down."),
    SUSPICIOUS_PAYLOAD(HttpStatus.BAD_REQUEST, "SEC_002", "Request blocked: potentially malicious content detected"),
    CSRF_VIOLATION(HttpStatus.FORBIDDEN, "SEC_003", "CSRF check failed"),

    // ==================== SYSTEM ====================
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SYS_001", "An unexpected error occurred"),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "SYS_002", "Service is temporarily unavailable");

    private final HttpStatus httpStatus;
    private final String code;
    private final String defaultMessage;
}
