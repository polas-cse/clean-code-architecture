package com.clean.code.architecture.module.audit.port.out;

import com.clean.code.architecture.common.enums.AuditAction;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * ✅ OUTPUT PORT — what the Audit use case needs from persistence.
 */
public interface AuditRepositoryPort {
    Mono<Void> insert(AuditAction action, UUID userId, String ipAddress,
                      String userAgent, String details);
}
