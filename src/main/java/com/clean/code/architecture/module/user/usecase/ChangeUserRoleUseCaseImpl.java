package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.ChangeUserRoleUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — admin: change a user's role.
 */
@Service
@RequiredArgsConstructor
public class ChangeUserRoleUseCaseImpl implements ChangeUserRoleUseCase {

    private final UserRepositoryPort userRepository;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<UserDtos.AdminUserResponse> execute(UUID userId, Role newRole) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setRole(newRole);
                    return userRepository.save(user);
                })
                .flatMap(u -> logAuditEvent.execute(AuditAction.ROLE_CHANGED, u.getId(), null, null, "New role: " + newRole)
                        .thenReturn(u))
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
