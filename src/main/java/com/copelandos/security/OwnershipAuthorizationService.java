package com.copelandos.security;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.users.entity.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Enforces ownership-based authorization in the service layer.
 * Never trust client-supplied owner identifiers.
 */
@Service
public class OwnershipAuthorizationService {

    public void assertCanModify(UserPrincipal currentUser, OwnedEntity entity) {
        if (currentUser.hasRole(Role.OWNER)) {
            return;
        }
        UUID ownerId = entity.getOwner().getId();
        if (ownerId.equals(currentUser.getId())) {
            return;
        }
        throw new AccessDeniedException("You do not have permission to modify this resource");
    }
}
