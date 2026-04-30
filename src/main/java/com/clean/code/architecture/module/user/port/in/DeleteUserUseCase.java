package com.clean.code.architecture.module.user.port.in;

import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — admin: soft-delete a user account.
 */
public interface DeleteUserUseCase {
    Mono<Void> execute(UUID userId);
}
