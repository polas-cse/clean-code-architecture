package com.clean.code.architecture.module.audit.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.audit.port.out.AuditRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — orchestrates audit logging.
 * Depends only on {@link AuditRepositoryPort} (output port).
 */
@Service
@RequiredArgsConstructor
public class LogAuditEventUseCaseImpl implements LogAuditEventUseCase {

    private final AuditRepositoryPort auditRepositoryPort;

    @Override
    public Mono<Void> execute(AuditAction action, UUID userId, String ipAddress,
                              String userAgent, String details) {
        return auditRepositoryPort.insert(action, userId, ipAddress, userAgent, details);
    }
}
