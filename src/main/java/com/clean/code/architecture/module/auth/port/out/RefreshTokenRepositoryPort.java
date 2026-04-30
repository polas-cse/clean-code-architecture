package com.clean.code.architecture.module.auth.port.out;

import com.clean.code.architecture.module.auth.domain.RefreshToken;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ OUTPUT PORT — what Auth use cases need from refresh-token persistence.
 */
public interface RefreshTokenRepositoryPort {

    Mono<RefreshToken> findByTokenHash(String tokenHash);

    Mono<RefreshToken> save(RefreshToken token);

    Mono<Integer> revokeByTokenHash(String tokenHash);

    Mono<Integer> revokeAllByUserId(UUID userId);

    Mono<Integer> deleteExpiredAndRevoked();
}
