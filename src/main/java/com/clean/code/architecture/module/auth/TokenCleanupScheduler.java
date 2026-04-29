package com.clean.code.architecture.module.auth;

import com.clean.code.architecture.module.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Hourly cleanup of expired and revoked refresh tokens.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;

    @Scheduled(fixedDelay = 3_600_000) // every hour
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteExpiredAndRevoked()
                .subscribe(
                        count -> log.info("Cleanup: removed {} expired/revoked tokens", count),
                        err   -> log.error("Token cleanup failed: {}", err.getMessage())
                );
    }
}
