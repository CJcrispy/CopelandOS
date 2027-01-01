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
                recipe.getImageUrl(),
                recipe.getSourceUrl(),
                new LinkedHashSet<>(recipe.getCategories()),
                mapIngredients(recipe.getIngredients()),
                mapSteps(recipe.getSteps()),
                recipe.getOwner().getId(),
                recipe.getOwner().getUsername(),
                recipe.getCreatedAt(),
                recipe.getUpdatedAt()
        );
    }

    public RecipeIngredientResponse toIngredientResponse(RecipeIngredient ingredient) {
        return new RecipeIngredientResponse(
                ingredient.getId(),
                ingredient.getIngredient().getName(),
                ingredient.getQuantity(),
                ingredient.getUnit()
        );
    }

    public RecipeStepResponse toStepResponse(RecipeStep step) {
        return new RecipeStepResponse(
                step.getId(),
                step.getStepNumber(),
                step.getInstruction()
        );
    }

    private List<RecipeIngredientResponse> mapIngredients(List<RecipeIngredient> ingredients) {
        return ingredients.stream()
                .map(this::toIngredientResponse)
                .toList();
    }

    private List<RecipeStepResponse> mapSteps(List<RecipeStep> steps) {
        return steps.stream()
                .map(this::toStepResponse)
                .toList();
    }
}
