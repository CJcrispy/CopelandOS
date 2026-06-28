package com.copelandos.recipes.service;

import com.copelandos.common.audit.AuditService;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeCreateRequest;
import com.copelandos.recipes.dto.RecipeFilterCriteria;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.dto.RecipeUpdateRequest;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.mapper.RecipeMapper;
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
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;
    private final AuditService auditService;

    public RecipeService(
            RecipeRepository recipeRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper,
            AuditService auditService
    ) {
        this.recipeRepository = recipeRepository;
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
        recipe.setTitle(request.title());
        recipe.setVisibility(Visibility.PRIVATE);
        recipe.setOwner(owner);

        Recipe saved = recipeRepository.save(recipe);
        auditService.recipeCreated(owner.getId(), saved.getId(), saved.getTitle());
        return recipeMapper.toResponse(saved);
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

    Recipe findRecipeOrThrow(UUID id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found"));
    }
}
