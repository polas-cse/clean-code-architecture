package com.clean.code.architecture.module.audit.port.in;

import com.clean.code.architecture.common.enums.AuditAction;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ INPUT PORT — log a security-relevant event.
 * Consumed by auth and user use cases.
 * Failures are swallowed — audit must never break business flow.
 */
public interface LogAuditEventUseCase {
    Mono<Void> execute(AuditAction action, UUID userId, String ipAddress,
                       String userAgent, String details);
}
