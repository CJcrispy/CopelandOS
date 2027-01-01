package com.copelandos.security;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.enums.Visibility;
import com.copelandos.users.entity.Role;
import org.springframework.stereotype.Service;

/**
 * Determines whether the current caller may view an owned resource based on {@link Visibility}.
 * Keep in step with {@link com.copelandos.common.specification.VisibilitySpecification}.
 */
@Service
public class VisibilityAuthorizationService {

    public boolean canView(UserPrincipal currentUser, OwnedEntity entity, Visibility visibility) {
        if (visibility == Visibility.PUBLIC) {
            return true;
        }
        if (currentUser == null) {
            return false;
        }
        if (currentUser.hasRole(Role.OWNER)) {
            return true;
        }
        if (visibility == Visibility.FAMILY && currentUser.hasRole(Role.MEMBER)) {
            return true;
        }
        return entity.getOwner().getId().equals(currentUser.getId());
    }
}
