package com.copelandos.recipes.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.recipes.entity.RecipeCategory;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record RecipeResponse(
        UUID id,
        String title,
        String description,
        Integer servings,
        Integer prepTimeMinutes,
        Integer cookTimeMinutes,
        Visibility visibility,
        String imageUrl,
        String sourceUrl,
        Set<RecipeCategory> categories,
        List<RecipeIngredientResponse> ingredients,
        List<RecipeStepResponse> steps,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
