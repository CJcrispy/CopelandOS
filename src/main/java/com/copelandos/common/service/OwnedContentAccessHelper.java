package com.copelandos.common.service;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.security.OwnershipAuthorizationService;
import com.copelandos.security.UserPrincipal;
import com.copelandos.security.VisibilityAuthorizationService;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

/**
 * Shared ownership and visibility checks for user-created content modules.
 */
@Component
public class OwnedContentAccessHelper {

    private final UserRepository userRepository;
    private final OwnershipAuthorizationService ownershipAuthorizationService;
    private final VisibilityAuthorizationService visibilityAuthorizationService;

    public OwnedContentAccessHelper(
            UserRepository userRepository,
            OwnershipAuthorizationService ownershipAuthorizationService,
            VisibilityAuthorizationService visibilityAuthorizationService
    ) {
        this.userRepository = userRepository;
        this.ownershipAuthorizationService = ownershipAuthorizationService;
        this.visibilityAuthorizationService = visibilityAuthorizationService;
    }

    /**
     * Resolves the persisted {@link User} for the authenticated principal to assign as content owner on create.
     *
     * @param currentUser authenticated caller
     * @return persisted owner entity
     * @throws ResourceNotFoundException when the user record no longer exists
     */
    public User resolveOwner(UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /**
     * Verifies the caller may view the owned resource.
     *
     * @param currentUser authenticated caller, or {@code null} for guests
     * @param entity      owned resource being accessed
     * @param visibility  visibility level of the resource
     * @throws AccessDeniedException when the caller is not permitted to view the resource
     */
    public void assertCanView(UserPrincipal currentUser, OwnedEntity entity, Visibility visibility) {
        if (!visibilityAuthorizationService.canView(currentUser, entity, visibility)) {
            throw new AccessDeniedException("You do not have permission to view this resource");
        }
    }

    /**
     * Verifies the caller may update or delete the owned resource.
     *
     * @param currentUser authenticated caller
     * @param entity      owned resource being modified
     * @throws AccessDeniedException when the caller is not permitted to modify the resource
     */
    public void assertCanModify(UserPrincipal currentUser, OwnedEntity entity) {
        ownershipAuthorizationService.assertCanModify(currentUser, entity);
    }
}
