package com.clean.code.architecture.module.auth.port.in;

import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — revoke ALL refresh tokens for a user (all sessions).
 */
public interface LogoutAllDevicesUseCase {
    Mono<Void> execute(String userId);
}
