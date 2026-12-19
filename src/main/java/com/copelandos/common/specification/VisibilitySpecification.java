package com.copelandos.common.specification;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.entity.VisibilityAware;
import com.copelandos.common.enums.Visibility;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds visibility predicates for owned content list queries.
 * Keep in step with {@link com.copelandos.security.VisibilityAuthorizationService}.
 */
public final class VisibilitySpecification {

    private VisibilitySpecification() {
    }

    public static <T extends OwnedEntity & VisibilityAware> Specification<T> visibleTo(UserPrincipal currentUser) {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            if (currentUser != null && currentUser.hasRole(Role.OWNER)) {
                return cb.conjunction();
            }
            if (currentUser == null) {
                return cb.equal(root.get("visibility"), Visibility.PUBLIC);
            }
            Join<T, User> owner = root.join("owner", JoinType.INNER);
            Predicate isPublic = cb.equal(root.get("visibility"), Visibility.PUBLIC);
            Predicate isOwn = cb.equal(owner.get("id"), currentUser.getId());
            if (currentUser.hasRole(Role.MEMBER)) {
                return cb.or(isPublic, isOwn, cb.equal(root.get("visibility"), Visibility.FAMILY));
            }
            return cb.or(isPublic, isOwn);
        };
    }
}
