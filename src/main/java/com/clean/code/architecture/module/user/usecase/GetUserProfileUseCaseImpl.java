package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.GetUserProfileUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — fetch the authenticated user's own profile.
 * Depends ONLY on {@link UserRepositoryPort} (output port).
 */
@Service
@RequiredArgsConstructor
public class GetUserProfileUseCaseImpl implements GetUserProfileUseCase {

    private final UserRepositoryPort userRepository;

    @Override
    public Mono<UserDtos.UserResponse> execute(UUID userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .map(user -> UserDtos.UserResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .status(user.getStatus().name())
                        .lastLoginAt(user.getLastLoginAt())
                        .createdAt(user.getCreatedAt())
                        .build());
    }
}
