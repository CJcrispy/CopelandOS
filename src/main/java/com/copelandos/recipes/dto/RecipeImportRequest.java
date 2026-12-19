package com.copelandos.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecipeImportRequest(
        @NotBlank @Size(max = 2048) String url
) {
}
