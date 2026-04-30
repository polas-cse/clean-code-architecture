package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.common.enums.UserStatus;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.ChangeUserStatusUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — admin: enable / disable / lock a user account.
 */
@Service
@RequiredArgsConstructor
public class ChangeUserStatusUseCaseImpl implements ChangeUserStatusUseCase {

    private final UserRepositoryPort userRepository;

    @Override
    public Mono<UserDtos.AdminUserResponse> execute(UUID userId, String status) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setStatus(UserStatus.valueOf(status.toUpperCase()));
                    return userRepository.save(user);
                })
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
                        .build());
    }
}
