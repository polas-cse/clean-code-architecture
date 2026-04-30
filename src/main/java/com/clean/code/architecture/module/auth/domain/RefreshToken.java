package com.clean.code.architecture.module.auth.domain;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ✅ DOMAIN ENTITY — Pure business object.
 * No framework annotations. Token validity logic lives here.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    private UUID id;
    private UUID userId;

    /** SHA-256 hash of the raw token — never store plaintext. */
    private String tokenHash;

    private LocalDateTime expiresAt;

    @Builder.Default
    private boolean revoked = false;

    private String userAgent;
    private String ipAddress;
    private LocalDateTime createdAt;

    // ─── Domain Behavior ────────────────────────────────────────

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isValid() {
        return !revoked && !isExpired();
    }
}
