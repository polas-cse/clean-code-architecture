package com.clean.code.architecture.module.auth.service;

import com.clean.code.architecture.module.auth.dto.AuthDtos;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Authentication service contract.
 * All implementations must be reactive (return Mono).
 */
public interface AuthService {

    /**
     * Authenticate user with email/password.
     * - Validates credentials
     * - Checks account status
     * - Records login attempt (success/failure)
     * - Issues access + refresh tokens
     */
    Mono<AuthDtos.LoginResponse> login(AuthDtos.LoginRequest request, ServerWebExchange exchange);

    /**
     * Register a new user account.
     * - Validates uniqueness of email and username
     * - Hashes password
     * - Creates account with ROLE_USER
     */
    Mono<AuthDtos.LoginResponse> register(AuthDtos.RegisterRequest request, ServerWebExchange exchange);

    /**
     * Rotate tokens using a valid refresh token.
     * - Validates refresh token
     * - Revokes old refresh token (rotation)
     * - Issues new access + refresh token pair
     */
    Mono<AuthDtos.TokenRefreshResponse> refreshToken(AuthDtos.RefreshTokenRequest request, ServerWebExchange exchange);

    /**
     * Invalidate the current session.
     * - Revokes the refresh token associated with this session
     * - Logs the action
     */
    Mono<Void> logout(String refreshToken, String userId);

    /**
     * Logout from all devices.
     * - Revokes ALL refresh tokens for this user
     */
    Mono<Void> logoutAllDevices(String userId);
}
