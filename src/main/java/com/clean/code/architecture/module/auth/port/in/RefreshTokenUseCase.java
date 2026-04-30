package com.clean.code.architecture.module.auth.port.in;

import com.clean.code.architecture.module.auth.dto.AuthDtos;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — rotate a refresh token and issue a new access token.
 */
public interface RefreshTokenUseCase {
    Mono<AuthDtos.TokenRefreshResponse> execute(AuthDtos.RefreshTokenRequest request, ServerWebExchange exchange);
}
