package com.copelandos.recipes.service;

import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeCategoryAddRequest;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeCategory;
import com.copelandos.recipes.mapper.RecipeMapper;
import com.copelandos.recipes.repository.RecipeRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RecipeCategoryService {

    private final RecipeService recipeService;
    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;

    public RecipeCategoryService(
            RecipeService recipeService,
            RecipeRepository recipeRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.recipeService = recipeService;
        this.recipeRepository = recipeRepository;
        this.recipeMapper = recipeMapper;
        this.accessHelper = accessHelper;
    }

    @Transactional
    public RecipeResponse addCategory(
            UUID recipeId,
            RecipeCategoryAddRequest request,
            UserPrincipal currentUser
    ) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        recipe.getCategories().add(request.category());
        return recipeMapper.toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public RecipeResponse removeCategory(
            UUID recipeId,
            RecipeCategory category,
            UserPrincipal currentUser
    ) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        recipe.getCategories().remove(category);
        return recipeMapper.toResponse(recipeRepository.save(recipe));
    }
}
