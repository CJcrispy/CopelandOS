package com.copelandos.recipes.repository;

import com.copelandos.recipes.entity.RecipeStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RecipeStepRepository extends JpaRepository<RecipeStep, UUID> {

    Optional<RecipeStep> findByIdAndRecipeId(UUID id, UUID recipeId);

    boolean existsByRecipeIdAndStepNumber(UUID recipeId, Integer stepNumber);

    boolean existsByRecipeIdAndStepNumberAndIdNot(UUID recipeId, Integer stepNumber, UUID id);

    @Query("SELECT COALESCE(MAX(s.stepNumber), 0) FROM RecipeStep s WHERE s.recipe.id = :recipeId")
    int findMaxStepNumberByRecipeId(@Param("recipeId") UUID recipeId);
}
