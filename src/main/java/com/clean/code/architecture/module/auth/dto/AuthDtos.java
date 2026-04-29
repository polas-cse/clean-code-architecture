package com.clean.code.architecture.module.auth.dto;

import com.clean.code.architecture.common.validation.SafeInput;
import com.clean.code.architecture.common.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

// =====================================================================
// Request DTOs
// =====================================================================

/** Login request payload */
public class AuthDtos {

    @Getter
    @Builder
    @Jacksonized
    public static class LoginRequest {

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        private final String email;

        @NotBlank(message = "Password is required")
        @Size(min = 1, max = 128, message = "Password must not exceed 128 characters")
        private final String password;
    }

    @Getter
    @Builder
    @Jacksonized
    public static class RegisterRequest {

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
        @SafeInput(maxLength = 50)
        private final String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        private final String email;

        @NotBlank(message = "Password is required")
        @StrongPassword
        private final String password;
    }

    @Getter
    @Builder
    @Jacksonized
    public static class RefreshTokenRequest {

        @NotBlank(message = "Refresh token is required")
        private final String refreshToken;
    }

    // =====================================================================
    // Response DTOs
    // =====================================================================

    @Getter
    @Builder
    public static class LoginResponse {
        private final String accessToken;
        private final String refreshToken;
        private final long accessTokenExpiresIn;
        private final String tokenType;
        private final UserInfo user;

        @Getter
        @Builder
        public static class UserInfo {
            private final UUID id;
            private final String username;
            private final String email;
            private final String role;
        }
    }

    @Getter
    @Builder
    public static class TokenRefreshResponse {
        private final String accessToken;
        private final long expiresIn;
        private final String tokenType;
    }
}
