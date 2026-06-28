package com.copelandos.recipes.dto;

import jakarta.validation.constraints.NotBlank;

public record RecipeIngredientRequest(
        @NotBlank String ingredientName,
        @NotBlank String quantity,
        String unit
) {
}
