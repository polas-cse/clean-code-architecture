package com.clean.code.architecture.module.user.usecase;

import com.clean.code.architecture.common.enums.AuditAction;
import com.clean.code.architecture.common.enums.UserStatus;
import com.clean.code.architecture.common.exception.AppException;
import com.clean.code.architecture.module.audit.port.in.LogAuditEventUseCase;
import com.clean.code.architecture.module.user.port.in.DeleteUserUseCase;
import com.clean.code.architecture.module.user.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ✅ USE CASE — admin: soft-delete a user (sets status = DELETED).
 */
@Service
@RequiredArgsConstructor
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final UserRepositoryPort userRepository;
    private final LogAuditEventUseCase logAuditEvent;

    @Override
    public Mono<Void> execute(UUID userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(AppException.notFound("User")))
                .flatMap(user -> {
                    user.setStatus(UserStatus.DELETED);
                    return userRepository.save(user);
                })
                .flatMap(u -> logAuditEvent.execute(AuditAction.USER_DELETED, u.getId(), null, null, null));
    }
}
