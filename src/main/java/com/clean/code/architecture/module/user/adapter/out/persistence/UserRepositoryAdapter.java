package com.clean.code.architecture.module.user.adapter.out.persistence;

import com.clean.code.architecture.module.auth.port.out.AuthUserQueryPort;
import com.clean.code.architecture.module.user.domain.User;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ ADAPTER (out) — bridges the domain ports to Spring Data R2DBC.
 *
 * Implements TWO ports:
 *  - {@link UserRepositoryPort}  → used by User use cases
 *  - {@link AuthUserQueryPort}   → used by Auth use cases (keeps modules decoupled)
 *
 * Dependency direction: Adapter → Spring Data Repository (infrastructure)
 *                       Domain Use Cases → Ports (interfaces) only
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort, AuthUserQueryPort {

    private final UserR2dbcRepository r2dbcRepository;
    private final UserEntityMapper mapper;

    @Override
    public Mono<User> findById(UUID id) {
        return r2dbcRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Mono<User> findByEmail(String email) {
        return r2dbcRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Mono<User> findByUsername(String username) {
        return r2dbcRepository.findByUsername(username).map(mapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        return r2dbcRepository.existsByEmail(email);
    }

    @Override
    public Mono<Boolean> existsByUsername(String username) {
        return r2dbcRepository.existsByUsername(username);
    }

    @Override
    public Mono<User> save(User user) {
        return r2dbcRepository.save(mapper.toEntity(user)).map(mapper::toDomain);
    }

    @Override
    public Flux<User> findByStatusPaged(String status, int limit, int offset) {
        return r2dbcRepository.findByStatusPaged(status, limit, offset).map(mapper::toDomain);
    }

    @Override
    public Mono<Long> countByStatus(String status) {
        return r2dbcRepository.countByStatus(status);
    }
}
