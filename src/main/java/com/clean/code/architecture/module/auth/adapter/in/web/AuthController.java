package com.clean.code.architecture.module.auth.adapter.in.web;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.port.in.*;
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
 * ✅ ADAPTER (in) — HTTP entry point for authentication flows.
 *
 * This controller is a thin adapter: it translates HTTP requests into
 * use case calls and wraps responses in {@link ApiResponse}.
 * Zero business logic lives here.
 *
 * POST /api/v1/auth/login           — public
 * POST /api/v1/auth/register        — public
 * POST /api/v1/auth/refresh         — public
 * POST /api/v1/auth/logout          — authenticated
 * POST /api/v1/auth/logout-all      — authenticated
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final LogoutAllDevicesUseCase logoutAllDevicesUseCase;

    @PostMapping("/login")
    public Mono<ApiResponse<AuthDtos.LoginResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request,
            ServerWebExchange exchange) {
        return loginUseCase.execute(request, exchange).map(ApiResponse::success);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<AuthDtos.LoginResponse>> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request,
            ServerWebExchange exchange) {
        return registerUseCase.execute(request, exchange)
                .map(r -> ApiResponse.success(r, "Account created successfully"));
    }

    @PostMapping("/refresh")
    public Mono<ApiResponse<AuthDtos.TokenRefreshResponse>> refresh(
            @Valid @RequestBody AuthDtos.RefreshTokenRequest request,
            ServerWebExchange exchange) {
        return refreshTokenUseCase.execute(request, exchange).map(ApiResponse::success);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<Void>> logout(
            @Valid @RequestBody AuthDtos.RefreshTokenRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return logoutUseCase.execute(request.getRefreshToken(), principal.getUserId().toString())
                .thenReturn(ApiResponse.<Void>message("Logged out successfully"));
    }

    @PostMapping("/logout-all")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<Void>> logoutAll(
            @AuthenticationPrincipal UserPrincipal principal) {
        return logoutAllDevicesUseCase.execute(principal.getUserId().toString())
                .thenReturn(ApiResponse.<Void>message("Logged out from all devices"));
    }
}
