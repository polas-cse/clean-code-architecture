package com.clean.code.architecture.module.admin.controller;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Admin-only user management endpoints.
 *
 * All routes under /api/v1/admin/** are restricted to ROLE_ADMIN
 * both here via @PreAuthorize AND at the SecurityConfig route level
 * (defense-in-depth: two independent checks).
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final UserService userService;

    /**
     * GET /api/v1/admin/users?page=0&size=20
     * Paginated user list.
     */
    @GetMapping
    public Mono<ApiResponse<UserDtos.PagedUsersResponse>> listUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {

        return userService.listUsers(page, size)
                .map(ApiResponse::success);
    }

    /**
     * GET /api/v1/admin/users/{id}
     */
    @GetMapping("/{id}")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> getUserById(@PathVariable UUID id) {
        return userService.getUserById(id)
                .map(ApiResponse::success);
    }

    /**
     * PATCH /api/v1/admin/users/{id}/role
     * Change user role.
     */
    @PatchMapping("/{id}/role")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> changeRole(
            @PathVariable UUID id,
            @Valid @RequestBody UserDtos.ChangeRoleRequest request) {

        return userService.changeRole(id, request.getRole())
                .map(user -> ApiResponse.success(user, "Role updated successfully"));
    }

    /**
     * PATCH /api/v1/admin/users/{id}/status
     * Enable/disable/lock an account.
     */
    @PatchMapping("/{id}/status")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> setStatus(
            @PathVariable UUID id,
            @RequestParam String status) {

        return userService.setStatus(id, status)
                .map(user -> ApiResponse.success(user, "Status updated"));
    }

    /**
     * DELETE /api/v1/admin/users/{id}
     * Soft-deletes a user.
     */
    @DeleteMapping("/{id}")
    public Mono<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        return userService.deleteUser(id)
                .thenReturn(ApiResponse.<Void>message("User deleted"));
    }
}
