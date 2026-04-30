package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — admin: fetch any user by ID.
 */
public interface GetUserByIdUseCase {
    Mono<UserDtos.AdminUserResponse> execute(UUID userId);
}
