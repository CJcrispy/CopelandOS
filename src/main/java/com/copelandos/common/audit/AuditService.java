package com.copelandos.common.audit;

import java.util.UUID;

/**
 * Records security-relevant events. Persistence will be added in a later iteration;
 * the default implementation logs to SLF4J.
 */
public interface AuditService {

    void loginSuccess(UUID userId, String username, String ipAddress);

    void loginFailure(String username, String ipAddress, String reason);

    void userCreated(UUID actorId, UUID createdUserId, String username);

    void userDeleted(UUID actorId, UUID deletedUserId, String username);

    void passwordReset(UUID actorId, UUID targetUserId, String username);
}
