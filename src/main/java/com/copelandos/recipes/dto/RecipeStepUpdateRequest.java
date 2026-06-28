package com.copelandos.recipes.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record RecipeStepUpdateRequest(
        @Min(1) Integer stepNumber,
        @Size(max = 5000) String instruction
) {
}
