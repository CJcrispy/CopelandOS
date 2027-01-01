package com.copelandos.recipes.dto;

import com.copelandos.recipes.entity.RecipeCategory;

import java.util.List;
import java.util.Set;

/**
 * What a recipe web page says, for the user to check. Nothing is saved.
 */
public record RecipeImportResponse(
        String title,
        String description,
        Integer servings,
        Integer prepTimeMinutes,
        Integer cookTimeMinutes,
        String imageUrl,
        String sourceUrl,
        Set<RecipeCategory> categories,
        List<String> ingredients,
        List<String> steps
) {
}
