package com.copelandos.common.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

/**
 * Shared predicate helpers for JPA specifications.
 */
public final class SpecificationUtils {

    private SpecificationUtils() {
    }

    public static Predicate containsIgnoreCase(
            CriteriaBuilder cb,
            Expression<String> field,
            String value
    ) {
        if (value == null || value.isBlank()) {
            return cb.conjunction();
        }
        String pattern = "%" + value.trim().toLowerCase() + "%";
        return cb.like(cb.lower(field), pattern);
    }
}
