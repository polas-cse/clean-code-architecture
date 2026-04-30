package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.GetAllUsersUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * ✅ USE CASE — admin: paginated list of all users.
 */
@Service
@RequiredArgsConstructor
public class GetAllUsersUseCaseImpl implements GetAllUsersUseCase {

    private final UserRepositoryPort userRepository;

    @Override
    public Mono<UserDtos.PagedUsersResponse> execute(int page, int size) {
        int offset = page * size;
        return userRepository.findByStatusPaged("ACTIVE", size, offset)
                .map(user -> UserDtos.AdminUserResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .status(user.getStatus().name())
                        .failedLoginAttempts(user.getFailedLoginAttempts())
                        .lockedUntil(user.getLockedUntil())
                        .lastLoginAt(user.getLastLoginAt())
                        .createdAt(user.getCreatedAt())
                        .updatedAt(user.getUpdatedAt())
                        .build())
                .collectList()
                .zipWith(userRepository.countByStatus("ACTIVE"))
                .map(tuple -> UserDtos.PagedUsersResponse.builder()
                        .users(tuple.getT1())
                        .total(tuple.getT2())
                        .page(page)
                        .size(size)
                        .build());
    }
}
