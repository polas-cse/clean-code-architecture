package com.clean.code.architecture.module.user.adapter.in.web;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.port.in.GetUserProfileUseCase;
import com.clean.code.architecture.module.user.port.in.UpdateUserProfileUseCase;
import com.clean.code.architecture.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * ✅ ADAPTER (in) — HTTP entry point for user self-service operations.
 *
 * GET  /api/v1/users/me   — get own profile
 * PATCH /api/v1/users/me  — update own profile
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final GetUserProfileUseCase getUserProfile;
    private final UpdateUserProfileUseCase updateUserProfile;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<UserDtos.UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        return getUserProfile.execute(principal.getUserId()).map(ApiResponse::success);
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<UserDtos.UserResponse>> updateMyProfile(
            @Valid @RequestBody UserDtos.UpdateProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return updateUserProfile.execute(principal.getUserId(), request)
                .map(u -> ApiResponse.success(u, "Profile updated successfully"));
    }
}
