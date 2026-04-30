package com.clean.code.architecture.module.auth.adapter.out.persistence;

import com.clean.code.architecture.module.auth.domain.RefreshToken;
import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ ADAPTER (out) — implements {@link RefreshTokenRepositoryPort} using Spring Data R2DBC.
 */
@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenR2dbcRepository r2dbcRepository;
    private final RefreshTokenEntityMapper mapper;

    @Override
    public Mono<RefreshToken> findByTokenHash(String tokenHash) {
        return r2dbcRepository.findByTokenHash(tokenHash).map(mapper::toDomain);
    }

    @Override
    public Mono<RefreshToken> save(RefreshToken token) {
        return r2dbcRepository.save(mapper.toEntity(token)).map(mapper::toDomain);
    }

    @Override
    public Mono<Integer> revokeByTokenHash(String tokenHash) {
        return r2dbcRepository.revokeByTokenHash(tokenHash);
    }

    @Override
    public Mono<Integer> revokeAllByUserId(UUID userId) {
        return r2dbcRepository.revokeAllByUserId(userId);
    }

    @Override
    public Mono<Integer> deleteExpiredAndRevoked() {
        return r2dbcRepository.deleteExpiredAndRevoked();
    }
}
