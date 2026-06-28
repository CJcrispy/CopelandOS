package com.copelandos.recipes.dto;

import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RecipeUpdateRequest(
        @Size(max = 255) String title,
        @Size(max = 5000) String description,
        @Positive Integer servings,
        @Min(0) Integer prepTimeMinutes,
        @Min(0) Integer cookTimeMinutes,
        Visibility visibility
) {
}
