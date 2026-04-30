package com.clean.code.architecture.module.auth.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.auth.port.in.LogoutAllDevicesUseCase;
import com.clean.code.architecture.module.auth.port.in.LogoutUseCase;
import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — logout (revoke one or all refresh tokens).
 * Implements both {@link LogoutUseCase} and {@link LogoutAllDevicesUseCase}.
 */
@Service
@RequiredArgsConstructor
public class LogoutUseCaseImpl implements LogoutUseCase, LogoutAllDevicesUseCase {

    private final RefreshTokenRepositoryPort tokenRepository;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<Void> execute(String refreshToken, String userId) {
        String hash = LoginUseCaseImpl.hashToken(refreshToken);
        return tokenRepository.revokeByTokenHash(hash)
                .flatMap(count -> logAuditEvent.execute(AuditAction.LOGOUT,
                        UUID.fromString(userId), null, null, "Single device"));
    }

    @Override
    public Mono<Void> execute(String userId) {
        UUID uid = UUID.fromString(userId);
        return tokenRepository.revokeAllByUserId(uid)
                .flatMap(count -> logAuditEvent.execute(AuditAction.LOGOUT, uid, null, null, "All devices"));
    }
}
