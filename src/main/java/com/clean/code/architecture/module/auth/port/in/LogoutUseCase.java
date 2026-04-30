package com.clean.code.architecture.module.auth.port.in;

import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — revoke a single refresh token (current session).
 */
public interface LogoutUseCase {
    Mono<Void> execute(String refreshToken, String userId);
}
