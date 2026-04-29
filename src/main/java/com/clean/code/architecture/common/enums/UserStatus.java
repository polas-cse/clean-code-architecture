package com.clean.code.architecture.common.enums;

/**
 * User account lifecycle states.
 */
public enum UserStatus {

    /** Normal active account */
    ACTIVE,

    /** Email not yet verified */
    PENDING_VERIFICATION,

    /** Temporarily locked due to failed login attempts */
    LOCKED,

    /** Permanently deactivated by admin */
    DISABLED,

    /** Deleted (soft-delete) */
    DELETED
}
