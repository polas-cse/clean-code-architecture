package com.clean.code.architecture.module.user.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ INFRASTRUCTURE — Spring Data R2DBC repository.
 *
 * Operates on {@link UserEntity}, NOT on the domain {@link com.clean.code.architecture.module.user.domain.User}.
 * Only {@link UserRepositoryAdapter} accesses this interface.
 */
@Repository
public interface UserR2dbcRepository extends R2dbcRepository<UserEntity, UUID> {

    Mono<UserEntity> findByEmail(String email);

    Mono<UserEntity> findByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    @Query("SELECT * FROM users WHERE status = :status ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    Flux<UserEntity> findByStatusPaged(String status, int limit, int offset);

    @Query("SELECT COUNT(*) FROM users WHERE status = :status")
    Mono<Long> countByStatus(String status);
}
