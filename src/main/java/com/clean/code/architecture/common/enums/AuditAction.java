package com.clean.code.architecture.common.enums;

/**
 * All auditable actions in the system.
 * Every sensitive operation gets logged with these codes.
 */
public enum AuditAction {
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    TOKEN_REFRESH,
    REGISTER,
    PASSWORD_CHANGE,
    PASSWORD_RESET_REQUEST,
    USER_CREATED,
    USER_UPDATED,
    USER_DELETED,
    USER_LOCKED,
    USER_UNLOCKED,
    ROLE_CHANGED,
    UNAUTHORIZED_ACCESS_ATTEMPT,
    RATE_LIMIT_EXCEEDED,
    SUSPICIOUS_REQUEST_BLOCKED
}
