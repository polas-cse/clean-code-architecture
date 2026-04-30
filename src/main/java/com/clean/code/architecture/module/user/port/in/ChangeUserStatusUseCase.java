package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — admin: enable / disable / lock an account.
 */
public interface ChangeUserStatusUseCase {
    Mono<UserDtos.AdminUserResponse> execute(UUID userId, String status);
}
