package com.clean.code.architecture.module.user.controller;

import com.clean.code.architecture.common.response.ApiResponse;
import com.clean.code.architecture.module.user.dto.UserDtos;
import com.clean.code.architecture.module.user.service.UserService;
import com.clean.code.architecture.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * User self-service profile endpoints.
 *
 * All endpoints require authentication (@PreAuthorize).
 * Role-specific operations are in AdminController.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * GET /api/v1/users/me
     * Returns the current user's own profile.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<UserDtos.UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {

        return userService.getMyProfile(principal.getUserId())
                .map(ApiResponse::success);
    }

    /**
     * PATCH /api/v1/users/me
     * Update username or email.
     */
    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Mono<ApiResponse<UserDtos.UserResponse>> updateMyProfile(
            @Valid @RequestBody UserDtos.UpdateProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return userService.updateMyProfile(principal.getUserId(), request)
                .map(updated -> ApiResponse.success(updated, "Profile updated successfully"));
    }
}
