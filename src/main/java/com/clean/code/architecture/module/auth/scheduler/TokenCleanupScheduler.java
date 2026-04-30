package com.clean.code.architecture.module.auth.scheduler;

import com.clean.code.architecture.module.auth.port.out.RefreshTokenRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * ✅ SCHEDULER — hourly cleanup of expired and revoked refresh tokens.
 * This is an infrastructure concern, not a use case.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {

    private final RefreshTokenRepositoryPort tokenRepository;

    @Scheduled(fixedDelay = 3_600_000)
    public void cleanupExpiredTokens() {
        tokenRepository.deleteExpiredAndRevoked()
                .subscribe(
                        count -> log.info("Token cleanup: removed {} expired/revoked tokens", count),
                        err   -> log.error("Token cleanup failed: {}", err.getMessage())
                );
    }
}
