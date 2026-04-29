package com.clean.code.architecture.module.auth.service.impl;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.AuditService;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.entity.RefreshToken;
import com.clean.code.architecture.module.auth.repository.RefreshTokenRepository;
import com.clean.code.architecture.module.auth.service.AuthService;
import com.clean.code.architecture.module.user.entity.User;
import com.clean.code.architecture.module.user.repository.UserRepository;
import com.clean.code.architecture.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    @Override
    public Mono<AuthDtos.LoginResponse> login(AuthDtos.LoginRequest request, ServerWebExchange exchange) {
        String ip = extractIp(exchange);
        String ua = extractUserAgent(exchange);

        return userRepository.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(AppException.unauthorized()))
                .flatMap(user -> {
                    if (user.isLocked()) {
                        return auditService.log(AuditAction.LOGIN_FAILED, user.getId(), ip, ua, "Account locked")
                                .then(Mono.error(AppException.accountLocked()));
                    }
                    if (!user.isActive()) {
                        return Mono.error(new AppException(ErrorCode.ACCOUNT_DISABLED));
                    }
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        user.recordFailedLogin();
                        return userRepository.save(user)
                                .flatMap(saved -> auditService.log(AuditAction.LOGIN_FAILED, saved.getId(), ip, ua, "Bad password"))
                                .then(Mono.error(AppException.unauthorized()));
                    }
                    user.recordSuccessfulLogin();
                    return userRepository.save(user)
                            .flatMap(saved -> issueTokenPair(saved, ip, ua));
                });
    }

    @Override
    public Mono<AuthDtos.LoginResponse> register(AuthDtos.RegisterRequest request, ServerWebExchange exchange) {
        String ip = extractIp(exchange);
        String ua = extractUserAgent(exchange);

        return Mono.zip(
                userRepository.existsByEmail(request.getEmail()),
                userRepository.existsByUsername(request.getUsername())
        ).flatMap(tuple -> {
            if (Boolean.TRUE.equals(tuple.getT1()))
                return Mono.error(AppException.conflict(ErrorCode.EMAIL_ALREADY_EXISTS));
            if (Boolean.TRUE.equals(tuple.getT2()))
                return Mono.error(AppException.conflict(ErrorCode.USERNAME_ALREADY_EXISTS));

            User newUser = User.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(Role.ROLE_USER)
                    .status(UserStatus.ACTIVE)
                    .failedLoginAttempts(0)
                    .build();

            return userRepository.save(newUser)
                    .flatMap(user -> auditService.log(AuditAction.REGISTER, user.getId(), ip, ua, null)
                            .then(issueTokenPair(user, ip, ua)));
        });
    }

    @Override
    public Mono<AuthDtos.TokenRefreshResponse> refreshToken(AuthDtos.RefreshTokenRequest request, ServerWebExchange exchange) {
        String tokenHash = hashToken(request.getRefreshToken());

        return refreshTokenRepository.findByTokenHash(tokenHash)
                .switchIfEmpty(Mono.error(new AppException(ErrorCode.REFRESH_TOKEN_INVALID)))
                .flatMap(stored -> {
                    if (!stored.isValid())
                        return Mono.error(new AppException(ErrorCode.REFRESH_TOKEN_INVALID));

                    return refreshTokenRepository.revokeByTokenHash(tokenHash)
                            .then(userRepository.findById(stored.getUserId()))
                            .switchIfEmpty(Mono.error(new AppException(ErrorCode.USER_NOT_FOUND)))
                            .flatMap(user -> {
                                String newAccessToken = jwtService.generateAccessToken(
                                        user.getId(), user.getEmail(), user.getRole());
                                return auditService.log(AuditAction.TOKEN_REFRESH, user.getId(),
                                        extractIp(exchange), extractUserAgent(exchange), null)
                                        .thenReturn(AuthDtos.TokenRefreshResponse.builder()
                                                .accessToken(newAccessToken)
                                                .expiresIn(jwtService.getAccessTokenExpiryMs() / 1000)
                                                .tokenType("Bearer")
                                                .build());
                            });
                });
    }

    @Override
    public Mono<Void> logout(String refreshToken, String userId) {
        String hash = hashToken(refreshToken);
        return refreshTokenRepository.revokeByTokenHash(hash)
                .flatMap(count -> auditService.log(AuditAction.LOGOUT, UUID.fromString(userId), null, null, null));
    }

    @Override
    public Mono<Void> logoutAllDevices(String userId) {
        UUID uid = UUID.fromString(userId);
        return refreshTokenRepository.revokeAllByUserId(uid)
                .flatMap(count -> auditService.log(AuditAction.LOGOUT, uid, null, null, "All devices"));
    }

    // ─── Helpers ───────────────────────────────────────────────────

    private Mono<AuthDtos.LoginResponse> issueTokenPair(User user, String ip, String ua) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String rawRefresh = jwtService.generateRefreshToken(user.getId(), user.getEmail(), user.getRole());

        RefreshToken rt = RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(hashToken(rawRefresh))
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshTokenExpiryMs() / 1000))
                .ipAddress(ip)
                .userAgent(ua)
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();

        return refreshTokenRepository.save(rt)
                .flatMap(saved -> auditService.log(AuditAction.LOGIN_SUCCESS, user.getId(), ip, ua, null))
                .thenReturn(AuthDtos.LoginResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(rawRefresh)
                        .accessTokenExpiresIn(jwtService.getAccessTokenExpiryMs() / 1000)
                        .tokenType("Bearer")
                        .user(AuthDtos.LoginResponse.UserInfo.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .email(user.getEmail())
                                .role(user.getRole().name())
                                .build())
                        .build());
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash token", e);
        }
    }

    private String extractIp(ServerWebExchange exchange) {
        String xff = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        var addr = exchange.getRequest().getRemoteAddress();
        return addr != null ? addr.getAddress().getHostAddress() : "unknown";
    }

    private String extractUserAgent(ServerWebExchange exchange) {
        String ua = exchange.getRequest().getHeaders().getFirst("User-Agent");
        return ua != null ? ua : "unknown";
    }
}
