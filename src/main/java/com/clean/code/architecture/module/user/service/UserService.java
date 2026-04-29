package com.clean.code.architecture.module.user.service;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.module.user.dto.UserDtos;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * User management service contract.
 */
public interface UserService {

    /** Get current user's profile */
    Mono<UserDtos.UserResponse> getMyProfile(UUID userId);

    /** Update current user's profile */
    Mono<UserDtos.UserResponse> updateMyProfile(UUID userId, UserDtos.UpdateProfileRequest request);

    // ==================== Admin Operations ====================

    /** Get any user by ID (admin only) */
    Mono<UserDtos.AdminUserResponse> getUserById(UUID id);

    /** List all users with pagination (admin only) */
    Mono<UserDtos.PagedUsersResponse> listUsers(int page, int size);

    /** Change a user's role (admin only) */
    Mono<UserDtos.AdminUserResponse> changeRole(UUID userId, Role newRole);

    /** Disable/enable a user account (admin only) */
    Mono<UserDtos.AdminUserResponse> setStatus(UUID userId, String status);

    /** Soft-delete a user (admin only) */
    Mono<Void> deleteUser(UUID userId);
}
