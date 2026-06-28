package com.copelandos.recipes.dto;

import java.util.UUID;

public record RecipeIngredientResponse(
        UUID id,
        String ingredientName,
        String quantity,
        String unit
) {
}
