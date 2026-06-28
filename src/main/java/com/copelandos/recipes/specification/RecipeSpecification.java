package com.copelandos.recipes.specification;

import com.copelandos.common.specification.SpecificationUtils;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.recipes.dto.RecipeFilterCriteria;
import com.copelandos.recipes.entity.Ingredient;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeCategory;
import com.copelandos.recipes.entity.RecipeIngredient;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RecipeSpecification {

    private RecipeSpecification() {
    }

    public static Specification<Recipe> withFilters(UserPrincipal currentUser, RecipeFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(VisibilitySpecification.<Recipe>visibleTo(currentUser).toPredicate(root, query, cb));

            if (criteria != null) {
                if (criteria.category() != null) {
                    Join<Recipe, RecipeCategory> categories = root.join("categories");
                    predicates.add(cb.equal(categories, criteria.category()));
                }
                if (criteria.title() != null && !criteria.title().isBlank()) {
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, root.get("title"), criteria.title()));
                }
                if (criteria.ingredient() != null && !criteria.ingredient().isBlank()) {
                    Join<Recipe, RecipeIngredient> recipeIngredients = root.join("ingredients");
                    Join<RecipeIngredient, Ingredient> ingredient = recipeIngredients.join("ingredient");
                    predicates.add(SpecificationUtils.containsIgnoreCase(cb, ingredient.get("name"), criteria.ingredient()));
                }
                if (criteria.ownerId() != null) {
                    Join<Recipe, User> owner = root.join("owner");
                    predicates.add(cb.equal(owner.get("id"), criteria.ownerId()));
                }
            }

            if (query != null) {
                query.distinct(true);
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
