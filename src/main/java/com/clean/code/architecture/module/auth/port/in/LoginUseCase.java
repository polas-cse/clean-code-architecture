package com.clean.code.architecture.module.auth.port.in;

import com.clean.code.architecture.module.auth.dto.AuthDtos;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — authenticate user with email + password, return token pair.
 */
public interface LoginUseCase {
    Mono<AuthDtos.LoginResponse> execute(AuthDtos.LoginRequest request, ServerWebExchange exchange);
}
