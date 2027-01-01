package com.copelandos.recipes.repository;

import com.copelandos.recipes.entity.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, UUID> {

    Optional<RecipeIngredient> findByIdAndRecipeId(UUID id, UUID recipeId);

    boolean existsByRecipeIdAndIngredientId(UUID recipeId, UUID ingredientId);

    @Query("SELECT COALESCE(MAX(i.sortOrder), 0) FROM RecipeIngredient i WHERE i.recipe.id = :recipeId")
    int findMaxSortOrderByRecipeId(@Param("recipeId") UUID recipeId);
}
