package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — admin: change a user's role.
 */
public interface ChangeUserRoleUseCase {
    Mono<UserDtos.AdminUserResponse> execute(UUID userId, Role newRole);
}
