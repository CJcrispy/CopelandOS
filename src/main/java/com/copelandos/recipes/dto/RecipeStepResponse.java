package com.copelandos.recipes.dto;

import java.util.UUID;

public record RecipeStepResponse(
        UUID id,
        Integer stepNumber,
        String instruction
) {
}
