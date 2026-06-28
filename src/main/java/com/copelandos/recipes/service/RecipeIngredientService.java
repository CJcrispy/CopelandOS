package com.copelandos.recipes.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeIngredientRequest;
import com.copelandos.recipes.dto.RecipeIngredientResponse;
import com.copelandos.recipes.dto.RecipeIngredientUpdateRequest;
import com.copelandos.recipes.entity.Ingredient;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeIngredient;
import com.copelandos.recipes.mapper.RecipeMapper;
import com.copelandos.recipes.repository.IngredientRepository;
import com.copelandos.recipes.repository.RecipeIngredientRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RecipeIngredientService {

    private final RecipeService recipeService;
    private final RecipeIngredientRepository recipeIngredientRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;

    public RecipeIngredientService(
            RecipeService recipeService,
            RecipeIngredientRepository recipeIngredientRepository,
            IngredientRepository ingredientRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.recipeService = recipeService;
        this.recipeIngredientRepository = recipeIngredientRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeMapper = recipeMapper;
        this.accessHelper = accessHelper;
    }

    @Transactional
    public RecipeIngredientResponse addIngredient(
            UUID recipeId,
            RecipeIngredientRequest request,
            UserPrincipal currentUser
    ) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        Ingredient ingredient = resolveIngredient(request.ingredientName());
        if (recipeIngredientRepository.existsByRecipeIdAndIngredientId(recipeId, ingredient.getId())) {
            throw new IllegalArgumentException("Ingredient already added to this recipe");
        }

        RecipeIngredient recipeIngredient = new RecipeIngredient();
        recipeIngredient.setRecipe(recipe);
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setQuantity(request.quantity());
        recipeIngredient.setUnit(request.unit());

        return recipeMapper.toIngredientResponse(recipeIngredientRepository.save(recipeIngredient));
    }

    @Transactional
    public RecipeIngredientResponse updateIngredient(
            UUID recipeId,
            UUID ingredientId,
            RecipeIngredientUpdateRequest request,
            UserPrincipal currentUser
    ) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        RecipeIngredient recipeIngredient = findIngredientOrThrow(recipeId, ingredientId);

        if (request.ingredientName() != null) {
            Ingredient ingredient = resolveIngredient(request.ingredientName());
            if (!ingredient.getId().equals(recipeIngredient.getIngredient().getId())
                    && recipeIngredientRepository.existsByRecipeIdAndIngredientId(recipeId, ingredient.getId())) {
                throw new IllegalArgumentException("Ingredient already added to this recipe");
            }
            recipeIngredient.setIngredient(ingredient);
        }
        if (request.quantity() != null) {
            recipeIngredient.setQuantity(request.quantity());
        }
        if (request.unit() != null) {
            recipeIngredient.setUnit(request.unit());
        }

        return recipeMapper.toIngredientResponse(recipeIngredientRepository.save(recipeIngredient));
    }

    @Transactional
    public void deleteIngredient(UUID recipeId, UUID ingredientId, UserPrincipal currentUser) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        RecipeIngredient recipeIngredient = findIngredientOrThrow(recipeId, ingredientId);
        recipeIngredientRepository.delete(recipeIngredient);
    }

    private RecipeIngredient findIngredientOrThrow(UUID recipeId, UUID ingredientId) {
        return recipeIngredientRepository.findByIdAndRecipeId(ingredientId, recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient not found"));
    }

    private Ingredient resolveIngredient(String name) {
        String trimmed = name.trim();
        return ingredientRepository.findByNameIgnoreCase(trimmed)
                .orElseGet(() -> ingredientRepository.save(new Ingredient(trimmed)));
    }
}
