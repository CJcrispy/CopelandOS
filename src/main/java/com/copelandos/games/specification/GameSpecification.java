package com.copelandos.games.specification;

import com.copelandos.common.specification.SpecificationUtils;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.games.dto.GameFilterCriteria;
import com.copelandos.games.entity.Game;
import com.copelandos.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class GameSpecification {

    private GameSpecification() {
    }

    public static Specification<Game> withFilters(UserPrincipal currentUser, GameFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(VisibilitySpecification.<Game>visibleTo(currentUser).toPredicate(root, query, cb));

            if (criteria != null) {
                if (criteria.genre() != null) {
                    predicates.add(cb.equal(root.get("genre"), criteria.genre()));
                }
                if (criteria.platform() != null) {
                    predicates.add(cb.equal(root.get("platform"), criteria.platform()));
                }
                if (criteria.gameStatus() != null) {
                    predicates.add(cb.equal(root.get("gameStatus"), criteria.gameStatus()));
                }
                if (criteria.title() != null && !criteria.title().isBlank()) {
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, root.get("title"), criteria.title()));
                }
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
