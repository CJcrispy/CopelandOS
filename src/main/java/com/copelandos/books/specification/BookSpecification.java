package com.copelandos.books.specification;

import com.copelandos.books.dto.BookFilterCriteria;
import com.copelandos.books.entity.Book;
import com.copelandos.common.specification.SpecificationUtils;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class BookSpecification {

    private BookSpecification() {
    }

    public static Specification<Book> withFilters(UserPrincipal currentUser, BookFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(VisibilitySpecification.<Book>visibleTo(currentUser).toPredicate(root, query, cb));

            if (criteria != null) {
                if (criteria.genre() != null) {
                    predicates.add(cb.equal(root.get("genre"), criteria.genre()));
                }
                if (criteria.author() != null && !criteria.author().isBlank()) {
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, root.get("author"), criteria.author()));
                }
                if (criteria.readingStatus() != null) {
                    predicates.add(cb.equal(root.get("readingStatus"), criteria.readingStatus()));
                }
                if (criteria.title() != null && !criteria.title().isBlank()) {
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, root.get("title"), criteria.title()));
                }
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
