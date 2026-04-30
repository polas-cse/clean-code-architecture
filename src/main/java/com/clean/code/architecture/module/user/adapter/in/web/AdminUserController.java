package com.clean.code.architecture.module.user.adapter.in.web;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ ADAPTER (in) — HTTP entry point for admin user management.
 *
 * All routes under /api/v1/admin/users are restricted to ROLE_ADMIN
 * both here (@PreAuthorize) AND in SecurityConfig (defense-in-depth).
 *
 * GET    /api/v1/admin/users              — paginated user list
 * GET    /api/v1/admin/users/{id}         — single user
 * PATCH  /api/v1/admin/users/{id}/role    — change role
 * PATCH  /api/v1/admin/users/{id}/status  — change status
 * DELETE /api/v1/admin/users/{id}         — soft delete
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminUserController {

    private final GetAllUsersUseCase getAllUsers;
    private final GetUserByIdUseCase getUserById;
    private final ChangeUserRoleUseCase changeUserRole;
    private final ChangeUserStatusUseCase changeUserStatus;
    private final DeleteUserUseCase deleteUser;

    @GetMapping
    public Mono<ApiResponse<UserDtos.PagedUsersResponse>> listUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return getAllUsers.execute(page, size).map(ApiResponse::success);
    }

    @GetMapping("/{id}")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> getUser(@PathVariable UUID id) {
        return getUserById.execute(id).map(ApiResponse::success);
    }

    @PatchMapping("/{id}/role")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> changeRole(
            @PathVariable UUID id,
            @Valid @RequestBody UserDtos.ChangeRoleRequest request) {
        return changeUserRole.execute(id, request.getRole())
                .map(u -> ApiResponse.success(u, "Role updated"));
    }

    @PatchMapping("/{id}/status")
    public Mono<ApiResponse<UserDtos.AdminUserResponse>> changeStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        return changeUserStatus.execute(id, status)
                .map(u -> ApiResponse.success(u, "Status updated"));
    }

    @DeleteMapping("/{id}")
    public Mono<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        return deleteUser.execute(id).thenReturn(ApiResponse.<Void>message("User deleted"));
    }
}
