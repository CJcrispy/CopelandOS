package com.copelandos.recipes.dto;

import com.copelandos.recipes.entity.RecipeCategory;
import jakarta.validation.constraints.NotNull;

public record RecipeCategoryAddRequest(
        @NotNull RecipeCategory category
) {
}
