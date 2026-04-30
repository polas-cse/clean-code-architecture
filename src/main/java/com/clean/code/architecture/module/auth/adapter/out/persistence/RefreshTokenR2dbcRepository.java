package com.clean.code.architecture.module.auth.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ INFRASTRUCTURE — Spring Data R2DBC repository for {@link RefreshTokenEntity}.
 */
@Repository
public interface RefreshTokenR2dbcRepository extends R2dbcRepository<RefreshTokenEntity, UUID> {

    Mono<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE refresh_tokens SET revoked = true WHERE token_hash = :tokenHash")
    Mono<Integer> revokeByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE refresh_tokens SET revoked = true WHERE user_id = :userId AND revoked = false")
    Mono<Integer> revokeAllByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM refresh_tokens WHERE expires_at < NOW() OR revoked = true")
    Mono<Integer> deleteExpiredAndRevoked();
}
