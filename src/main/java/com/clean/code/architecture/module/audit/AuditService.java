package com.clean.code.architecture.module.audit;

import com.clean.code.architecture.common.enums.AuditAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Audit logging service.
 *
 * All security-relevant actions are recorded here.
 * Uses raw DatabaseClient for simple INSERT — no entity mapping overhead.
 *
 * Failures are logged but not propagated (audit must not break business flow).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final DatabaseClient databaseClient;

    /**
     * Log an audit event. Returns Mono<Void> — caller can chain or fire-and-forget.
     */
    public Mono<Void> log(AuditAction action, UUID userId, String ipAddress,
                          String userAgent, String details) {
        return databaseClient.sql("""
                        INSERT INTO audit_logs (user_id, action, ip_address, user_agent, status, details, created_at)
                        VALUES (:userId, :action, :ip, :ua, 'INFO', :details, :now)
                        """)
                .bind("userId", userId != null ? userId : UUID.randomUUID())
                .bind("action", action.name())
                .bind("ip", ipAddress != null ? ipAddress : "unknown")
                .bind("ua", userAgent != null ? userAgent : "unknown")
                .bind("details", details != null ? details : "")
                .bind("now", LocalDateTime.now())
                .then()
                .doOnError(e -> log.error("Failed to write audit log for action {}: {}", action, e.getMessage()))
                .onErrorResume(e -> Mono.empty()); // Never fail business logic due to audit failure
    }
}
