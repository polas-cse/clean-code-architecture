package com.clean.code.architecture.module.auth.repository;

import com.clean.code.architecture.module.auth.entity.RefreshToken;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends R2dbcRepository<RefreshToken, UUID> {

    Mono<RefreshToken> findByTokenHash(String tokenHash);

    /** Revoke all tokens for a user (logout all devices) */
    @Modifying
    @Query("UPDATE refresh_tokens SET revoked = true WHERE user_id = :userId AND revoked = false")
    Mono<Integer> revokeAllByUserId(UUID userId);

    /** Revoke one specific token */
    @Modifying
    @Query("UPDATE refresh_tokens SET revoked = true WHERE token_hash = :tokenHash")
    Mono<Integer> revokeByTokenHash(String tokenHash);

    /** Clean up expired tokens (run via scheduler) */
    @Modifying
    @Query("DELETE FROM refresh_tokens WHERE expires_at < NOW() OR revoked = true")
    Mono<Integer> deleteExpiredAndRevoked();
}
