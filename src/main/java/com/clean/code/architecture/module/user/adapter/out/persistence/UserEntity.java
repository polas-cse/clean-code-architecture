package com.clean.code.architecture.module.user.adapter.out.persistence;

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
 * ✅ INFRASTRUCTURE — R2DBC persistence entity.
 *
 * Lives in the adapter layer. The domain {@code User} has zero knowledge
 * of this class. {@link UserEntityMapper} bridges the two.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("users")
public class UserEntity {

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
}
