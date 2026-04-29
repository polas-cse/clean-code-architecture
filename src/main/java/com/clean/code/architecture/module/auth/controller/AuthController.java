package com.clean.code.architecture.module.auth.controller;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.service.AuthService;
import com.clean.code.architecture.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Authentication endpoints.
 *
 * POST /api/v1/auth/login          — public
 * POST /api/v1/auth/register       — public
 * POST /api/v1/auth/refresh        — public (uses refresh token)
 * POST /api/v1/auth/logout         — authenticated
 * POST /api/v1/auth/logout-all     — authenticated
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Mono<ApiResponse<AuthDtos.LoginResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request,
            ServerWebExchange exchange) {

        return authService.login(request, exchange)
                .map(ApiResponse::success);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<AuthDtos.LoginResponse>> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request,
            ServerWebExchange exchange) {

        return authService.register(request, exchange)
                .map(response -> ApiResponse.success(response, "Account created successfully"));
    }

    @PostMapping("/refresh")
    public Mono<ApiResponse<AuthDtos.TokenRefreshResponse>> refreshToken(
            @Valid @RequestBody AuthDtos.RefreshTokenRequest request,
            ServerWebExchange exchange) {

        return authService.refreshToken(request, exchange)
                .map(ApiResponse::success);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<Void>> logout(
            @Valid @RequestBody AuthDtos.RefreshTokenRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return authService.logout(request.getRefreshToken(), principal.getUserId().toString())
                .thenReturn(ApiResponse.<Void>message("Logged out successfully"));
    }

    @PostMapping("/logout-all")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<Void>> logoutAllDevices(
            @AuthenticationPrincipal UserPrincipal principal) {

        return authService.logoutAllDevices(principal.getUserId().toString())
                .thenReturn(ApiResponse.<Void>message("Logged out from all devices"));
    }
}
