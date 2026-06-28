package com.copelandos.recipes.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.recipes.validation.UniqueStepNumbers;
import com.copelandos.recipes.entity.RecipeCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public record RecipeCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 5000) String description,
        @Positive Integer servings,
        @Min(0) Integer prepTimeMinutes,
        @Min(0) Integer cookTimeMinutes,
        @NotNull Visibility visibility,
        Set<RecipeCategory> categories,
        @Valid List<RecipeIngredientRequest> ingredients,
        @Valid @UniqueStepNumbers List<RecipeStepRequest> steps
) {
}
