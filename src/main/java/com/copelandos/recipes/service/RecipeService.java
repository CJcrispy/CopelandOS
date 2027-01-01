package com.copelandos.recipes.service;

import com.copelandos.common.audit.AuditService;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeCreateRequest;
import com.copelandos.recipes.dto.RecipeFilterCriteria;
import com.copelandos.recipes.dto.RecipeIngredientRequest;
import com.copelandos.recipes.dto.RecipeResponse;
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

import java.util.UUID;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;
    private final AuditService auditService;

    public RecipeService(
            RecipeRepository recipeRepository,
            IngredientRepository ingredientRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper,
            AuditService auditService
    ) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeMapper = recipeMapper;
        this.accessHelper = accessHelper;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> list(UserPrincipal currentUser, RecipeFilterCriteria criteria, Pageable pageable) {
        Page<Recipe> page = recipeRepository.findAll(
                RecipeSpecification.withFilters(currentUser, criteria),
                pageable
        );
        return PageResponse.from(page.map(recipeMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public RecipeResponse getById(UUID id, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanView(currentUser, recipe, recipe.getVisibility());
        return recipeMapper.toResponse(recipe);
    }

    @Transactional
    public RecipeResponse create(RecipeCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);

        Recipe recipe = new Recipe();
        recipe.setOwner(owner);
        copyDetails(request, recipe);
        addContents(request, recipe);

        Recipe saved = recipeRepository.save(recipe);
        auditService.recipeCreated(owner.getId(), saved.getId(), saved.getTitle());
        return recipeMapper.toResponse(saved);
    }

    @Transactional
    public RecipeResponse replace(UUID id, RecipeCreateRequest request, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanModify(currentUser, recipe);

        copyDetails(request, recipe);
        recipe.getCategories().clear();
        recipe.getIngredients().clear();
        recipe.getSteps().clear();
        // Hibernate inserts before it deletes, and the old step numbers would clash with the new ones.
        recipeRepository.flush();
        addContents(request, recipe);
        recipeRepository.flush();
        return recipeMapper.toResponse(recipe);
    }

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

        return recipeMapper.toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Recipe recipe = findRecipeOrThrow(id);
        accessHelper.assertCanModify(currentUser, recipe);
        recipeRepository.delete(recipe);
    }

    private static void copyDetails(RecipeCreateRequest request, Recipe recipe) {
        recipe.setTitle(request.title().trim());
        recipe.setDescription(request.description());
        recipe.setServings(request.servings());
        recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        recipe.setCookTimeMinutes(request.cookTimeMinutes());
        recipe.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
        recipe.setImageUrl(request.imageUrl());
        recipe.setSourceUrl(request.sourceUrl());
    }

    private void addContents(RecipeCreateRequest request, Recipe recipe) {
        if (request.categories() != null) {
            recipe.getCategories().addAll(request.categories());
        }
        if (request.ingredients() != null) {
            for (RecipeIngredientRequest line : request.ingredients()) {
                RecipeIngredient ingredient = new RecipeIngredient();
                ingredient.setRecipe(recipe);
                ingredient.setIngredient(resolveIngredient(line.ingredientName()));
                ingredient.setQuantity(line.quantity());
                ingredient.setUnit(line.unit());
                ingredient.setSortOrder(recipe.getIngredients().size() + 1);
                recipe.getIngredients().add(ingredient);
            }
        }
        if (request.steps() != null) {
            for (String instruction : request.steps()) {
                RecipeStep step = new RecipeStep();
                step.setRecipe(recipe);
                step.setStepNumber(recipe.getSteps().size() + 1);
                step.setInstruction(instruction);
                recipe.getSteps().add(step);
            }
        }
    }

    /** Finds an ingredient in the shared list by name, or adds it. */
    Ingredient resolveIngredient(String name) {
        String trimmed = name.trim();
        return ingredientRepository.findByNameIgnoreCase(trimmed)
                .orElseGet(() -> ingredientRepository.save(new Ingredient(trimmed)));
    }

    Recipe findRecipeOrThrow(UUID id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found"));
    }
}
