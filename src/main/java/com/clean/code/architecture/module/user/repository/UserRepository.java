package com.clean.code.architecture.module.user.repository;

import com.clean.code.architecture.module.user.entity.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Reactive R2DBC repository for User entity.
 * All methods return Mono/Flux — fully non-blocking.
 */
@Repository
public interface UserRepository extends R2dbcRepository<User, UUID> {

    Mono<User> findByEmail(String email);

    Mono<User> findByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    Flux<User> findAllByRole(String role);

    /**
     * Soft search — safe parameterized query (no SQL injection risk).
     * Spring Data R2DBC uses positional parameters, not string concatenation.
     */
    @Query("SELECT * FROM users WHERE status = :status ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    Flux<User> findByStatusPaged(String status, int limit, int offset);

    @Query("SELECT COUNT(*) FROM users WHERE status = :status")
    Mono<Long> countByStatus(String status);
}
