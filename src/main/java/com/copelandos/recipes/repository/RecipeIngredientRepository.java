package com.copelandos.recipes.repository;

import com.copelandos.recipes.entity.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, UUID> {

    Optional<RecipeIngredient> findByIdAndRecipeId(UUID id, UUID recipeId);

    boolean existsByRecipeIdAndIngredientId(UUID recipeId, UUID ingredientId);
}
