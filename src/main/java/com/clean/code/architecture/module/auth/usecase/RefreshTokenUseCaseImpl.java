package com.clean.code.architecture.module.auth.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.common.exception.ErrorCode;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.auth.dto.AuthDtos;
import com.clean.code.architecture.module.auth.port.in.RefreshTokenUseCase;
import com.clean.code.architecture.module.auth.port.out.AuthUserQueryPort;
import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import com.clean.code.architecture.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * ✅ USE CASE — rotate refresh token and issue a new access token.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenUseCaseImpl implements RefreshTokenUseCase {

    private final RefreshTokenRepositoryPort tokenRepository;
    private final AuthUserQueryPort userQueryPort;
    private final JwtService jwtService;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<AuthDtos.TokenRefreshResponse> execute(AuthDtos.RefreshTokenRequest request, ServerWebExchange exchange) {
        String tokenHash = LoginUseCaseImpl.hashToken(request.getRefreshToken());

        return tokenRepository.findByTokenHash(tokenHash)
                .switchIfEmpty(Mono.error(new AppException(ErrorCode.REFRESH_TOKEN_INVALID)))
                .flatMap(stored -> {
                    if (!stored.isValid())
                        return Mono.error(new AppException(ErrorCode.REFRESH_TOKEN_INVALID));

                    return tokenRepository.revokeByTokenHash(tokenHash)
                            .then(userQueryPort.findById(stored.getUserId()))
                            .switchIfEmpty(Mono.error(new AppException(ErrorCode.USER_NOT_FOUND)))
                            .flatMap(user -> {
                                String newAccess = jwtService.generateAccessToken(
                                        user.getId(), user.getEmail(), user.getRole());

                                String ip = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
                                String ua = exchange.getRequest().getHeaders().getFirst("User-Agent");

                                return logAuditEvent.execute(AuditAction.TOKEN_REFRESH, user.getId(), ip, ua, null)
                                        .thenReturn(AuthDtos.TokenRefreshResponse.builder()
                                                .accessToken(newAccess)
                                                .expiresIn(jwtService.getAccessTokenExpiryMs() / 1000)
                                                .tokenType("Bearer")
                                                .build());
                            });
                });
    }
}
