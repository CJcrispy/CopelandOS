package com.copelandos.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecipeIngredientRequest(
        @NotBlank @Size(max = 255) String ingredientName,
        @Size(max = 50) String quantity,
        @Size(max = 50) String unit
) {
}
