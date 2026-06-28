package com.copelandos.recipes.mapper;

import com.copelandos.recipes.dto.RecipeIngredientResponse;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.dto.RecipeStepResponse;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeIngredient;
import com.copelandos.recipes.entity.RecipeStep;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

@Component
public class RecipeMapper {

    public RecipeResponse toResponse(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getServings(),
                recipe.getPrepTimeMinutes(),
                recipe.getCookTimeMinutes(),
                recipe.getVisibility(),
                new LinkedHashSet<>(recipe.getCategories()),
                mapIngredients(recipe.getIngredients()),
                mapSteps(recipe.getSteps()),
                recipe.getOwner().getId(),
                recipe.getOwner().getUsername(),
                recipe.getCreatedAt(),
                recipe.getUpdatedAt()
        );
    }

    private List<RecipeIngredientResponse> mapIngredients(List<RecipeIngredient> ingredients) {
        return ingredients.stream()
                .map(ingredient -> new RecipeIngredientResponse(
                        ingredient.getId(),
                        ingredient.getIngredient().getName(),
                        ingredient.getQuantity(),
                        ingredient.getUnit()
                ))
                .toList();
    }

    private List<RecipeStepResponse> mapSteps(List<RecipeStep> steps) {
        return steps.stream()
                .map(step -> new RecipeStepResponse(
                        step.getId(),
                        step.getStepNumber(),
                        step.getInstruction()
                ))
                .toList();
    }
}
