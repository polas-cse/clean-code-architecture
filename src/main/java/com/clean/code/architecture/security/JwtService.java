package com.clean.code.architecture.security;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * JWT token lifecycle management.
 *
 * Tokens contain:
 *   sub   = user ID (UUID)
 *   email = user email
 *   role  = ROLE_ADMIN | ROLE_USER | ...
 *   jti   = unique token ID (enables per-token revocation)
 *   type  = ACCESS | REFRESH
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private static final String CLAIM_ROLE    = "role";
    private static final String CLAIM_EMAIL   = "email";
    private static final String CLAIM_TYPE    = "type";
    private static final String TYPE_ACCESS   = "ACCESS";
    private static final String TYPE_REFRESH  = "REFRESH";

    private final AppProperties appProperties;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes = appProperties.getJwt().getSecret()
                .getBytes(StandardCharsets.UTF_8);
        // Ensure key is at least 256-bit for HS256
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 characters");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // ==================== Token Generation ====================

    public String generateAccessToken(UUID userId, String email, Role role) {
        return buildToken(userId.toString(), email, role, TYPE_ACCESS,
                appProperties.getJwt().getAccessTokenExpiryMs());
    }

    public String generateRefreshToken(UUID userId, String email, Role role) {
        return buildToken(userId.toString(), email, role, TYPE_REFRESH,
                appProperties.getJwt().getRefreshTokenExpiryMs());
    }

    private String buildToken(String subject, String email, Role role, String type, long expiryMs) {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .claim(CLAIM_EMAIL, email)
                .claim(CLAIM_ROLE, role.name())
                .claim(CLAIM_TYPE, type)
                .id(UUID.randomUUID().toString())          // jti — unique per token
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiryMs))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    // ==================== Token Validation ====================

    public Claims validateAndParseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            log.debug("JWT token expired");
            throw ex;
        } catch (JwtException ex) {
            log.warn("Invalid JWT token: {}", ex.getMessage());
            throw ex;
        }
    }

    public boolean isAccessToken(Claims claims) {
        return TYPE_ACCESS.equals(claims.get(CLAIM_TYPE, String.class));
    }

    public boolean isRefreshToken(Claims claims) {
        return TYPE_REFRESH.equals(claims.get(CLAIM_TYPE, String.class));
    }

    // ==================== Authentication Object ====================

    /**
     * Convert JWT claims into a Spring Security Authentication object.
     */
    public Authentication getAuthentication(Claims claims) {
        String roleStr = claims.get(CLAIM_ROLE, String.class);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleStr);

        UserPrincipal principal = UserPrincipal.builder()
                .userId(UUID.fromString(claims.getSubject()))
                .email(claims.get(CLAIM_EMAIL, String.class))
                .role(Role.valueOf(roleStr))
                .jti(claims.getId())
                .build();

        return new UsernamePasswordAuthenticationToken(principal, null, List.of(authority));
    }

    // ==================== Helpers ====================

    public UUID extractUserId(Claims claims) {
        return UUID.fromString(claims.getSubject());
    }

    public String extractEmail(Claims claims) {
        return claims.get(CLAIM_EMAIL, String.class);
    }

    public Role extractRole(Claims claims) {
        return Role.valueOf(claims.get(CLAIM_ROLE, String.class));
    }

    public long getAccessTokenExpiryMs() {
        return appProperties.getJwt().getAccessTokenExpiryMs();
    }

    public long getRefreshTokenExpiryMs() {
        return appProperties.getJwt().getRefreshTokenExpiryMs();
    }
}
