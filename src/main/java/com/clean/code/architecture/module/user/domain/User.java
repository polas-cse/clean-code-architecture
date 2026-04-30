package com.clean.code.architecture.module.user.domain;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ✅ DOMAIN ENTITY — Pure business object.
 *
 * Rules:
 *  - Zero framework dependency (no Spring, no R2DBC, no JPA)
 *  - Owns its own business invariants (locking, login tracking)
 *  - Never references infrastructure or application layers
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID id;
    private String username;
    private String email;
    private String password;
    private Role role;
    private UserStatus status;

    @Builder.Default
    private int failedLoginAttempts = 0;
    private LocalDateTime lockedUntil;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ─── Domain Behavior ────────────────────────────────────────

    /** Auto-unlocks if lock window has passed. */
    public boolean isLocked() {
        if (status == UserStatus.LOCKED) {
            if (lockedUntil != null && lockedUntil.isBefore(LocalDateTime.now())) {
                return false; // caller must persist unlock
            }
            return true;
        }
        return false;
    }

    /** Records a failed login; auto-locks account after 5 failures. */
    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.status = UserStatus.LOCKED;
            this.lockedUntil = LocalDateTime.now().plusMinutes(15);
        }
    }

    /** Resets failure state after a successful login. */
    public void recordSuccessfulLogin() {
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
        this.lastLoginAt = LocalDateTime.now();
        if (UserStatus.LOCKED.equals(this.status)) {
            this.status = UserStatus.ACTIVE;
        }
    }

    /** Returns true only if the account is in ACTIVE state. */
    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status);
    }
}
