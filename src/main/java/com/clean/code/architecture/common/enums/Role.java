package com.clean.code.architecture.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * System roles with authority hierarchy.
 * ADMIN > MODERATOR > USER > GUEST
 */
@Getter
@RequiredArgsConstructor
public enum Role {

    ROLE_ADMIN("admin", 100),
    ROLE_MODERATOR("moderator", 50),
    ROLE_USER("user", 10),
    ROLE_GUEST("guest", 1);

    private final String displayName;
    private final int authorityLevel;

    /** Strip the ROLE_ prefix for Spring Security authority comparison */
    public String getAuthority() {
        return this.name();
    }

    /** Check if this role has at least the authority of another role */
    public boolean hasAtLeastAuthority(Role other) {
        return this.authorityLevel >= other.authorityLevel;
    }
}
