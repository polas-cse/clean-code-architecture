package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — driven by the HTTP adapter (controller).
 * Returns the authenticated user's own profile.
 */
public interface GetUserProfileUseCase {
    Mono<UserDtos.UserResponse> execute(UUID userId);
}
