package com.copelandos.common.audit;

import java.util.Set;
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

    void passwordChanged(UUID actorId, UUID targetUserId, String username, boolean selfService);

    void rolesChanged(
            UUID actorId,
            UUID targetUserId,
            String username,
            Set<String> previousRoles,
            Set<String> newRoles
    );

    void ownerAction(UUID actorId, String action, String resourceType, String resourceId, String detail);

    void bookCreated(UUID ownerId, UUID bookId, String title);

    void recipeCreated(UUID ownerId, UUID recipeId, String title);

    void projectCreated(UUID ownerId, UUID projectId, String title);
}
