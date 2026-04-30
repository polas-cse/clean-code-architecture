package com.clean.code.architecture.module.user.port.in;

import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;

/**
 * ✅ INPUT PORT — admin: paginated list of all users.
 */
public interface GetAllUsersUseCase {
    Mono<UserDtos.PagedUsersResponse> execute(int page, int size);
}
