package com.clean.code.architecture.module.auth.adapter.out.persistence;

import com.clean.code.architecture.module.auth.domain.RefreshToken;
import org.springframework.stereotype.Component;

/**
 * ✅ INFRASTRUCTURE — Mapper between domain {@link RefreshToken} and {@link RefreshTokenEntity}.
 */
@Component
public class RefreshTokenEntityMapper {

    public RefreshToken toDomain(RefreshTokenEntity entity) {
        if (entity == null) return null;
        return RefreshToken.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .tokenHash(entity.getTokenHash())
                .expiresAt(entity.getExpiresAt())
                .revoked(entity.isRevoked())
                .userAgent(entity.getUserAgent())
                .ipAddress(entity.getIpAddress())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public RefreshTokenEntity toEntity(RefreshToken domain) {
        if (domain == null) return null;
        return RefreshTokenEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .tokenHash(domain.getTokenHash())
                .expiresAt(domain.getExpiresAt())
                .revoked(domain.isRevoked())
                .userAgent(domain.getUserAgent())
                .ipAddress(domain.getIpAddress())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
