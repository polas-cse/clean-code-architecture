package com.clean.code.architecture.module.user.entity;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User domain entity mapped to the `users` table via R2DBC.
 *
 * Note: R2DBC entities do NOT use @Entity or JPA annotations.
 * Use @Table and @Column from spring-data-relational.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("users")
public class User {

    @Id
    private UUID id;

    @Column("username")
    private String username;

    @Column("email")
    private String email;

    @Column("password")
    private String password;

    @Column("role")
    private Role role;

    @Column("status")
    private UserStatus status;

    @Column("failed_login_attempts")
    @Builder.Default
    private int failedLoginAttempts = 0;

    @Column("locked_until")
    private LocalDateTime lockedUntil;

    @Column("last_login_at")
    private LocalDateTime lastLoginAt;

    @CreatedDate
    @Column("created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column("updated_at")
    private LocalDateTime updatedAt;

    // ==================== Domain behavior ====================

    /** Check if account is currently locked */
    public boolean isLocked() {
        if (status == UserStatus.LOCKED) {
            if (lockedUntil != null && lockedUntil.isBefore(LocalDateTime.now())) {
                // Auto-unlock — caller must persist this
                return false;
            }
            return true;
        }
        return false;
    }

    /** Increment failed attempts; auto-lock after threshold */
    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.status = UserStatus.LOCKED;
            this.lockedUntil = LocalDateTime.now().plusMinutes(15);
        }
    }

    /** Reset after successful login */
    public void recordSuccessfulLogin() {
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
        this.lastLoginAt = LocalDateTime.now();
        if (this.status == UserStatus.LOCKED) {
            this.status = UserStatus.ACTIVE;
        }
    }

    /** Check if account is usable */
    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status);
    }
}
