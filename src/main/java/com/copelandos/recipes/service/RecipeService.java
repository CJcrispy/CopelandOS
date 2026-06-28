package com.copelandos.recipes.service;

import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeCreateRequest;
import com.copelandos.recipes.dto.RecipeFilterCriteria;
import com.copelandos.recipes.dto.RecipeIngredientRequest;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.dto.RecipeStepRequest;
import com.copelandos.recipes.dto.RecipeUpdateRequest;
import com.copelandos.recipes.entity.Ingredient;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeIngredient;
import com.copelandos.recipes.entity.RecipeStep;
import com.copelandos.recipes.mapper.RecipeMapper;
import com.copelandos.recipes.repository.IngredientRepository;
import com.copelandos.recipes.repository.RecipeRepository;
import com.copelandos.recipes.specification.RecipeSpecification;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;

    public RecipeService(
            RecipeRepository recipeRepository,
            IngredientRepository ingredientRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeMapper = recipeMapper;
        this.accessHelper = accessHelper;
    }

    /**
     * Returns a paginated list of recipes visible to the caller, optionally filtered and sorted.
     *
     * @param currentUser authenticated caller, or {@code null} for guests (public recipes only)
     * @param criteria    optional filter criteria combined with AND semantics
     * @param pageable    pagination and sort parameters
     * @return page of recipe responses visible to the caller
     */
    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> list(UserPrincipal currentUser, RecipeFilterCriteria criteria, Pageable pageable) {
        Page<Recipe> page = recipeRepository.findAll(
                RecipeSpecification.withFilters(currentUser, criteria),
                pageable
        );
        return PageResponse.from(page.map(recipeMapper::toResponse));
    }

    /**
     * Returns a single recipe when the caller is permitted to view it.
     *
     * @param id          recipe identifier
     * @param currentUser authenticated caller, or {@code null} for guests
     * @return recipe response including ingredients and steps
     * @throws ResourceNotFoundException when the recipe does not exist
     */
    @Transactional(readOnly = true)
    public RecipeResponse getById(UUID id, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanView(currentUser, recipe, recipe.getVisibility());
        return recipeMapper.toResponse(recipe);
    }

    /**
     * Creates a recipe owned by the authenticated user.
     *
     * @param request     validated create payload
     * @param currentUser authenticated caller
     * @return persisted recipe response
     */
    @Transactional
    public RecipeResponse create(RecipeCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);

        Recipe recipe = new Recipe();
        recipe.setTitle(request.title());
        recipe.setDescription(request.description());
        recipe.setServings(request.servings());
        recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        recipe.setCookTimeMinutes(request.cookTimeMinutes());
        recipe.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
        if (request.categories() != null) {
            recipe.setCategories(new HashSet<>(request.categories()));
        }
        recipe.setOwner(owner);

        applyIngredients(recipe, request.ingredients());
        applySteps(recipe, request.steps());

        return recipeMapper.toResponse(recipeRepository.save(recipe));
    }

    /**
     * Partially updates a recipe when the caller is permitted to modify it.
     *
     * @param id          recipe identifier
     * @param request     validated patch payload; {@code null} fields are ignored
     * @param currentUser authenticated caller
     * @return updated recipe response
     * @throws ResourceNotFoundException when the recipe does not exist
     */
    @Transactional
    public RecipeResponse update(UUID id, RecipeUpdateRequest request, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanModify(currentUser, recipe);

        if (request.title() != null) {
            recipe.setTitle(request.title());
        }
        if (request.description() != null) {
            recipe.setDescription(request.description());
        }
        if (request.servings() != null) {
            recipe.setServings(request.servings());
        }
        if (request.prepTimeMinutes() != null) {
            recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        }
        if (request.cookTimeMinutes() != null) {
            recipe.setCookTimeMinutes(request.cookTimeMinutes());
        }
        if (request.visibility() != null) {
            recipe.setVisibility(request.visibility());
        }
        if (request.categories() != null) {
            recipe.setCategories(new HashSet<>(request.categories()));
        }
        if (request.ingredients() != null) {
            recipe.getIngredients().clear();
            applyIngredients(recipe, request.ingredients());
        }
        if (request.steps() != null) {
            recipe.getSteps().clear();
            applySteps(recipe, request.steps());
        }

        return recipeMapper.toResponse(recipeRepository.save(recipe));
    }

    /**
     * Deletes a recipe when the caller is permitted to modify it.
     *
     * @param id          recipe identifier
     * @param currentUser authenticated caller
     * @throws ResourceNotFoundException when the recipe does not exist
     */
    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanModify(currentUser, recipe);
        recipeRepository.delete(recipe);
    }

    private Recipe findRecipeOrThrow(UUID id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found"));
    }

    private void applyIngredients(Recipe recipe, List<RecipeIngredientRequest> ingredientRequests) {
        if (ingredientRequests == null || ingredientRequests.isEmpty()) {
            return;
        }
        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (RecipeIngredientRequest request : ingredientRequests) {
            Ingredient ingredient = ingredientRepository.findByNameIgnoreCase(request.ingredientName().trim())
                    .orElseGet(() -> ingredientRepository.save(new Ingredient(request.ingredientName().trim())));

            RecipeIngredient recipeIngredient = new RecipeIngredient();
            recipeIngredient.setRecipe(recipe);
            recipeIngredient.setIngredient(ingredient);
            recipeIngredient.setQuantity(request.quantity());
            recipeIngredient.setUnit(request.unit());
            recipeIngredients.add(recipeIngredient);
        }
        recipe.getIngredients().addAll(recipeIngredients);
    }

    private void applySteps(Recipe recipe, List<RecipeStepRequest> stepRequests) {
        if (stepRequests == null || stepRequests.isEmpty()) {
            return;
        }
        List<RecipeStep> steps = new ArrayList<>();
        for (RecipeStepRequest request : stepRequests) {
            RecipeStep step = new RecipeStep();
            step.setRecipe(recipe);
            step.setStepNumber(request.stepNumber());
            step.setInstruction(request.instruction());
            steps.add(step);
        }
        recipe.getSteps().addAll(steps);
    }
}
