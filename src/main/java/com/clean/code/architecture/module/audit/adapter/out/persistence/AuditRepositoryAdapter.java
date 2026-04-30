package com.clean.code.architecture.module.audit.adapter.out.persistence;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.module.audit.port.out.AuditRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ✅ ADAPTER (out) — persists audit events using raw {@link DatabaseClient}.
 * Failures are swallowed here so audit never interrupts business flow.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditRepositoryAdapter implements AuditRepositoryPort {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<Void> insert(AuditAction action, UUID userId, String ipAddress,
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
                .doOnError(e -> log.error("Audit write failed [{}]: {}", action, e.getMessage()))
                .onErrorResume(e -> Mono.empty());
    }
}
