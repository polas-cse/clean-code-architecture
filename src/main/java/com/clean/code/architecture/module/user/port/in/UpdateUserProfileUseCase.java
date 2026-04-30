package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — allows the authenticated user to update their own profile.
 */
public interface UpdateUserProfileUseCase {
    Mono<UserDtos.UserResponse> execute(UUID userId, UserDtos.UpdateProfileRequest request);
}
