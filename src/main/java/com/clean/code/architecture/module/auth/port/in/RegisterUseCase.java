package com.clean.code.architecture.module.auth.port.in;

import com.clean.code.architecture.module.auth.dto.AuthDtos;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — register a new user account.
 */
public interface RegisterUseCase {
    Mono<AuthDtos.LoginResponse> execute(AuthDtos.RegisterRequest request, ServerWebExchange exchange);
}
