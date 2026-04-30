package com.clean.code.architecture.module.auth.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.auth.domain.RefreshToken;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.port.in.LoginUseCase;
import com.clean.code.architecture.module.auth.port.out.AuthUserQueryPort;
import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import com.clean.code.architecture.module.user.domain.User;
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

/**
 * ✅ USE CASE — authenticate user with email + password.
 *
 * Depends on:
 *  - {@link AuthUserQueryPort}          (output port → user persistence)
 *  - {@link RefreshTokenRepositoryPort} (output port → token persistence)
 *  - {@link LogAuditEventUseCase}       (input port → audit)
 *  - {@link JwtService}                 (security infrastructure)
 *  - {@link PasswordEncoder}            (security infrastructure)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginUseCaseImpl implements LoginUseCase {

    private final AuthUserQueryPort userQueryPort;
    private final RefreshTokenRepositoryPort tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<AuthDtos.LoginResponse> execute(AuthDtos.LoginRequest request, ServerWebExchange exchange) {
        String ip = extractIp(exchange);
        String ua = extractUserAgent(exchange);

        return userQueryPort.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(AppException.unauthorized()))
                .flatMap(user -> {
                    if (user.isLocked()) {
                        return logAuditEvent.execute(AuditAction.LOGIN_FAILED, user.getId(), ip, ua, "Account locked")
                                .then(Mono.error(AppException.accountLocked()));
                    }
                    if (!user.isActive()) {
                        return Mono.error(new AppException(ErrorCode.ACCOUNT_DISABLED));
                    }
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        user.recordFailedLogin();
                        return userQueryPort.save(user)
                                .flatMap(saved -> logAuditEvent.execute(AuditAction.LOGIN_FAILED, saved.getId(), ip, ua, "Bad password"))
                                .then(Mono.error(AppException.unauthorized()));
                    }
                    user.recordSuccessfulLogin();
                    return userQueryPort.save(user)
                            .flatMap(saved -> issueTokenPair(saved, ip, ua));
                });
    }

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

        return tokenRepository.save(rt)
                .flatMap(saved -> logAuditEvent.execute(AuditAction.LOGIN_SUCCESS, user.getId(), ip, ua, null))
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

    static String hashToken(String token) {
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
