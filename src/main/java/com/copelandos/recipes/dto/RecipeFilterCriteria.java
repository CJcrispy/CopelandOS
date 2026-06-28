package com.copelandos.recipes.dto;

import com.copelandos.recipes.entity.RecipeCategory;

import java.util.UUID;

public record RecipeFilterCriteria(
        RecipeCategory category,
        String title,
        String ingredient,
        UUID ownerId
) {
}
