package com.copelandos.common.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * SLF4J-backed audit implementation. Swap for a persistent store when requirements mature.
 */
@Service
public class Slf4jAuditService implements AuditService {

    private static final Logger log = LoggerFactory.getLogger(Slf4jAuditService.class);

    @Override
    public void loginSuccess(UUID userId, String username, String ipAddress) {
        log.info("AUDIT login_success userId={} username={} ip={}", userId, username, ipAddress);
    }

    @Override
    public void loginFailure(String username, String ipAddress, String reason) {
        log.warn("AUDIT login_failure username={} ip={} reason={}", username, ipAddress, reason);
    }

    @Override
    public void userCreated(UUID actorId, UUID createdUserId, String username) {
        log.info("AUDIT user_created actorId={} createdUserId={} username={}", actorId, createdUserId, username);
    }

    @Override
    public void userDeleted(UUID actorId, UUID deletedUserId, String username) {
        log.info("AUDIT user_deleted actorId={} deletedUserId={} username={}", actorId, deletedUserId, username);
    }

    @Override
    public void passwordReset(UUID actorId, UUID targetUserId, String username) {
        log.info("AUDIT password_reset actorId={} targetUserId={} username={}", actorId, targetUserId, username);
    }
}
