package com.clean.code.architecture.module.user.service.impl;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.AuditService;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.entity.User;
import com.clean.code.architecture.module.user.repository.UserRepository;
import com.clean.code.architecture.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    @Override
    public Mono<UserDtos.UserResponse> getMyProfile(UUID userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .map(this::toUserResponse);
    }

    @Override
    public Mono<UserDtos.UserResponse> updateMyProfile(UUID userId, UserDtos.UpdateProfileRequest request) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> validateEmailChange(user, request))
                .flatMap(user -> validateUsernameChange(user, request))
                .flatMap(userRepository::save)
                .flatMap(u -> auditService.log(AuditAction.USER_UPDATED, u.getId(), null, null, null)
                        .thenReturn(u))
                .map(this::toUserResponse);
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

    @Override
    public Mono<UserDtos.AdminUserResponse> getUserById(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .map(this::toAdminUserResponse);
    }

    @Override
    public Mono<UserDtos.PagedUsersResponse> listUsers(int page, int size) {
        int offset = page * size;
        return userRepository.findByStatusPaged("ACTIVE", size, offset)
                .map(this::toAdminUserResponse)
                .collectList()
                .zipWith(userRepository.countByStatus("ACTIVE"))
                .map(tuple -> UserDtos.PagedUsersResponse.builder()
                        .users(tuple.getT1())
                        .total(tuple.getT2())
                        .page(page)
                        .size(size)
                        .build());
    }

    @Override
    public Mono<UserDtos.AdminUserResponse> changeRole(UUID userId, Role newRole) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setRole(newRole);
                    return userRepository.save(user);
                })
                .flatMap(u -> auditService.log(AuditAction.ROLE_CHANGED, u.getId(), null, null, "New role: " + newRole)
                        .thenReturn(u))
                .map(this::toAdminUserResponse);
    }

    @Override
    public Mono<UserDtos.AdminUserResponse> setStatus(UUID userId, String status) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setStatus(UserStatus.valueOf(status.toUpperCase()));
                    return userRepository.save(user);
                })
                .map(this::toAdminUserResponse);
    }

    @Override
    public Mono<Void> deleteUser(UUID userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setStatus(UserStatus.DELETED);
                    return userRepository.save(user);
                })
                .flatMap(u -> auditService.log(AuditAction.USER_DELETED, u.getId(), null, null, null));
    }

    // ─── Mappers ───────────────────────────────────────────────────

    private UserDtos.UserResponse toUserResponse(User user) {
        return UserDtos.UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private UserDtos.AdminUserResponse toAdminUserResponse(User user) {
        return UserDtos.AdminUserResponse.builder()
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
                .build();
    }
}
