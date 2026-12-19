package com.copelandos.recipes.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.recipes.entity.RecipeCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

/**
 * A whole recipe, for creating one or replacing everything in an existing one. Only the title is
 * required. On replace, anything left out is cleared.
 */
public record RecipeCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 5000) String description,
        @Positive Integer servings,
        @Min(0) Integer prepTimeMinutes,
        @Min(0) Integer cookTimeMinutes,
        Visibility visibility,
        @Size(max = 2048) @Pattern(regexp = "(https?://|/api/photos/).+", message = "must be a web address")
        String imageUrl,
        @Size(max = 2048) @Pattern(regexp = "https?://.+", message = "must be a web address")
        String sourceUrl,
        Set<@NotNull RecipeCategory> categories,
        @Size(max = 200) List<@NotNull @Valid RecipeIngredientRequest> ingredients,
        @Size(max = 200) List<@NotBlank @Size(max = 5000) String> steps
) {
}
