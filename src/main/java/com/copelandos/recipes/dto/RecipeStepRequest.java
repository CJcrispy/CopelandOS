package com.copelandos.recipes.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RecipeStepRequest(
        @Min(1) Integer stepNumber,
        @NotBlank String instruction
) {
}
