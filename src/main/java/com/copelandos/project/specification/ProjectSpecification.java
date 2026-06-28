package com.copelandos.project.specification;

import com.copelandos.common.specification.SpecificationUtils;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.project.dto.ProjectFilterCriteria;
import com.copelandos.project.entity.Project;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.Role;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProjectSpecification {

    private ProjectSpecification() {
    }

    public static Specification<Project> withFilters(UserPrincipal currentUser, ProjectFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(VisibilitySpecification.<Project>visibleTo(currentUser).toPredicate(root, query, cb));

            if (criteria != null) {
                if (criteria.status() != null) {
                    predicates.add(cb.equal(root.get("status"), criteria.status()));
                }
                if (criteria.priority() != null) {
                    predicates.add(cb.equal(root.get("priority"), criteria.priority()));
                }
                if (criteria.category() != null) {
                    predicates.add(cb.equal(root.get("category"), criteria.category()));
                }
                if (criteria.favorite() != null) {
                    predicates.add(cb.equal(root.get("favorite"), criteria.favorite()));
                }
                if (criteria.title() != null && !criteria.title().isBlank()) {
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, root.get("title"), criteria.title()));
                }
                if (criteria.ownerId() != null) {
                    if (currentUser.hasRole(Role.OWNER)) {
                        predicates.add(cb.equal(root.get("owner").get("id"), criteria.ownerId()));
                    } else {
                        predicates.add(cb.equal(root.get("owner").get("id"), currentUser.getId()));
                    }
                }
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
