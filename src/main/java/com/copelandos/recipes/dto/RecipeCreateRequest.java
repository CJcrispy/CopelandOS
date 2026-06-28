package com.copelandos.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecipeCreateRequest(
        @NotBlank @Size(max = 255) String title
) {
}
