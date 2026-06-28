package com.copelandos.common.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

/**
 * Structured SLF4J audit logging. Never logs passwords, tokens, or credential material.
 */
@Service
public class Slf4jAuditService implements AuditService {

    private static final Logger log = LoggerFactory.getLogger(Slf4jAuditService.class);

    @Override
    public void loginSuccess(UUID userId, String username, String ipAddress) {
        log.info("event=authentication_success userId={} username={} ip={}", userId, username, ipAddress);
    }

    @Override
    public void loginFailure(String username, String ipAddress, String reason) {
        log.warn("event=authentication_failure username={} ip={} reason={}", username, ipAddress, reason);
    }

    @Override
    public void userCreated(UUID actorId, UUID createdUserId, String username) {
        log.info("event=user_creation actorId={} userId={} username={}", actorId, createdUserId, username);
    }

    @Override
    public void userDeleted(UUID actorId, UUID deletedUserId, String username) {
        log.info("event=user_deletion actorId={} userId={} username={}", actorId, deletedUserId, username);
    }

    @Override
    public void passwordChanged(UUID actorId, UUID targetUserId, String username, boolean selfService) {
        log.info(
                "event=password_change actorId={} userId={} username={} selfService={}",
                actorId,
                targetUserId,
                username,
                selfService
        );
    }

    @Override
    public void rolesChanged(
            UUID actorId,
            UUID targetUserId,
            String username,
            Set<String> previousRoles,
            Set<String> newRoles
    ) {
        log.info(
                "event=role_change actorId={} userId={} username={} previousRoles={} newRoles={}",
                actorId,
                targetUserId,
                username,
                previousRoles,
                newRoles
        );
    }

    @Override
    public void ownerAction(UUID actorId, String action, String resourceType, String resourceId, String detail) {
        log.info(
                "event=owner_action actorId={} action={} resourceType={} resourceId={} detail={}",
                actorId,
                action,
                resourceType,
                resourceId,
                detail
        );
    }

    @Override
    public void bookCreated(UUID ownerId, UUID bookId, String title) {
        log.info("event=book_creation ownerId={} bookId={} title={}", ownerId, bookId, title);
    }

    @Override
    public void recipeCreated(UUID ownerId, UUID recipeId, String title) {
        log.info("event=recipe_creation ownerId={} recipeId={} title={}", ownerId, recipeId, title);
    }

    @Override
    public void projectCreated(UUID ownerId, UUID projectId, String title) {
        log.info("event=project_creation ownerId={} projectId={} title={}", ownerId, projectId, title);
    }
}
