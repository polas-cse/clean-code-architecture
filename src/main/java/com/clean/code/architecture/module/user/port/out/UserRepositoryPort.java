package com.clean.code.architecture.module.user.port.out;

import com.clean.code.architecture.module.user.domain.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ OUTPUT PORT — what the application needs from persistence.
 *
 * Use cases depend ONLY on this interface.
 * The concrete adapter (Spring Data + R2DBC) lives in the infrastructure layer
 * and implements this port — making it fully swappable.
 */
public interface UserRepositoryPort {

    Mono<User> findById(UUID id);

    Mono<User> findByEmail(String email);

    Mono<User> findByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    Mono<User> save(User user);

    Flux<User> findByStatusPaged(String status, int limit, int offset);

    Mono<Long> countByStatus(String status);
}
