package com.clean.code.architecture.module.user.dto;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.validation.SafeInput;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserDtos {

    /** Public-safe user representation — never includes password */
    @Getter
    @Builder
    public static class UserResponse {
        private final UUID id;
        private final String username;
        private final String email;
        private final String role;
        private final String status;
        private final LocalDateTime lastLoginAt;
        private final LocalDateTime createdAt;
    }

    /** Admin view includes additional fields */
    @Getter
    @Builder
    public static class AdminUserResponse {
        private final UUID id;
        private final String username;
        private final String email;
        private final String role;
        private final String status;
        private final int failedLoginAttempts;
        private final LocalDateTime lockedUntil;
        private final LocalDateTime lastLoginAt;
        private final LocalDateTime createdAt;
        private final LocalDateTime updatedAt;
    }

    /** Update profile request */
    @Getter
    @Builder
    @Jacksonized
    public static class UpdateProfileRequest {

        @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
        @SafeInput(maxLength = 50)
        private final String username;

        @Email(message = "Must be a valid email address")
        @Size(max = 150)
        private final String email;
    }

    /** Admin role change request */
    @Getter
    @Builder
    @Jacksonized
    public static class ChangeRoleRequest {
        private final Role role;
    }

    /** Paginated user list */
    @Getter
    @Builder
    public static class PagedUsersResponse {
        private final java.util.List<AdminUserResponse> users;
        private final long total;
        private final int page;
        private final int size;
    }
}
