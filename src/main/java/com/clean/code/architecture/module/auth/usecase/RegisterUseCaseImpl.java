package com.clean.code.architecture.module.auth.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.port.in.RegisterUseCase;
import com.clean.code.architecture.module.auth.port.out.AuthUserQueryPort;
import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import com.clean.code.architecture.module.user.domain.User;
import com.clean.code.architecture.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * ✅ USE CASE — register a new user account with ROLE_USER.
 */
@Service
@RequiredArgsConstructor
public class RegisterUseCaseImpl implements RegisterUseCase {

    private final AuthUserQueryPort userQueryPort;
    private final RefreshTokenRepositoryPort tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<AuthDtos.LoginResponse> execute(AuthDtos.RegisterRequest request, ServerWebExchange exchange) {
        String ip = extractIp(exchange);
        String ua = extractUserAgent(exchange);

        return Mono.zip(
                userQueryPort.existsByEmail(request.getEmail()),
                userQueryPort.existsByUsername(request.getUsername())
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

            return userQueryPort.save(newUser)
                    .flatMap(user -> {
                        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
                        String rawRefresh = jwtService.generateRefreshToken(user.getId(), user.getEmail(), user.getRole());

                        com.clean.code.architecture.module.auth.domain.RefreshToken rt =
                                com.clean.code.architecture.module.auth.domain.RefreshToken.builder()
                                        .userId(user.getId())
                                        .tokenHash(LoginUseCaseImpl.hashToken(rawRefresh))
                                        .expiresAt(java.time.LocalDateTime.now()
                                                .plusSeconds(jwtService.getRefreshTokenExpiryMs() / 1000))
                                        .ipAddress(ip).userAgent(ua).revoked(false)
                                        .createdAt(java.time.LocalDateTime.now())
                                        .build();

                        return tokenRepository.save(rt)
                                .flatMap(t -> logAuditEvent.execute(AuditAction.REGISTER, user.getId(), ip, ua, null))
                                .thenReturn(AuthDtos.LoginResponse.builder()
                                        .accessToken(access)
                                        .refreshToken(rawRefresh)
                                        .accessTokenExpiresIn(jwtService.getAccessTokenExpiryMs() / 1000)
                                        .tokenType("Bearer")
                                        .user(AuthDtos.LoginResponse.UserInfo.builder()
                                                .id(user.getId()).username(user.getUsername())
                                                .email(user.getEmail()).role(user.getRole().name())
                                                .build())
                                        .build());
                    });
        });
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
