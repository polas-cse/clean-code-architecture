package com.clean.code.architecture.module.auth.port.out;

import com.clean.code.architecture.module.user.domain.User;
import reactor.core.publisher.Mono;

/**
 * ✅ OUTPUT PORT — what the Auth module needs from User persistence.
 *
 * Auth use cases depend on THIS interface, not on the User module's
 * repository directly. The UserRepositoryAdapter (in user/adapter/out)
 * implements both UserRepositoryPort and this interface.
 *
 * This keeps auth and user modules decoupled at the use-case layer.
 */
public interface AuthUserQueryPort {

    Mono<User> findByEmail(String email);

    Mono<User> findById(java.util.UUID id);

    Mono<Boolean> existsByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    Mono<User> save(User user);
}
