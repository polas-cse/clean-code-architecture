package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.user.domain.User;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.UpdateUserProfileUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — update current user's username or email.
 */
@Service
@RequiredArgsConstructor
public class UpdateUserProfileUseCaseImpl implements UpdateUserProfileUseCase {

    private final UserRepositoryPort userRepository;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<UserDtos.UserResponse> execute(UUID userId, UserDtos.UpdateProfileRequest request) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> validateEmailChange(user, request))
                .flatMap(user -> validateUsernameChange(user, request))
                .flatMap(userRepository::save)
                .flatMap(u -> logAuditEvent.execute(AuditAction.USER_UPDATED, u.getId(), null, null, null)
                        .thenReturn(u))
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

    private Mono<User> validateEmailChange(User user, UserDtos.UpdateProfileRequest req) {
        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            return userRepository.existsByEmail(req.getEmail()).flatMap(exists -> {
                if (Boolean.TRUE.equals(exists))
                    return Mono.error(AppException.conflict(ErrorCode.EMAIL_ALREADY_EXISTS));
                user.setEmail(req.getEmail());
                return Mono.just(user);
            });
        }
        return Mono.just(user);
    }

    private Mono<User> validateUsernameChange(User user, UserDtos.UpdateProfileRequest req) {
        if (req.getUsername() != null && !req.getUsername().equals(user.getUsername())) {
            return userRepository.existsByUsername(req.getUsername()).flatMap(exists -> {
                if (Boolean.TRUE.equals(exists))
                    return Mono.error(AppException.conflict(ErrorCode.USERNAME_ALREADY_EXISTS));
                user.setUsername(req.getUsername());
                return Mono.just(user);
            });
        }
        return Mono.just(user);
    }
}
