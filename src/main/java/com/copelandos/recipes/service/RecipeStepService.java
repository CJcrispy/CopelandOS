package com.copelandos.recipes.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.recipes.dto.RecipeStepRequest;
import com.copelandos.recipes.dto.RecipeStepResponse;
import com.copelandos.recipes.dto.RecipeStepUpdateRequest;
import com.copelandos.recipes.entity.Recipe;
import com.copelandos.recipes.entity.RecipeStep;
import com.copelandos.recipes.mapper.RecipeMapper;
import com.copelandos.recipes.repository.RecipeStepRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RecipeStepService {

    private final RecipeService recipeService;
    private final RecipeStepRepository recipeStepRepository;
    private final RecipeMapper recipeMapper;
    private final OwnedContentAccessHelper accessHelper;

    public RecipeStepService(
            RecipeService recipeService,
            RecipeStepRepository recipeStepRepository,
            RecipeMapper recipeMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.recipeService = recipeService;
        this.recipeStepRepository = recipeStepRepository;
        this.recipeMapper = recipeMapper;
        this.accessHelper = accessHelper;
    }

    @Transactional
    public RecipeStepResponse addStep(UUID recipeId, RecipeStepRequest request, UserPrincipal currentUser) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        int stepNumber = request.stepNumber() != null
                ? request.stepNumber()
                : recipeStepRepository.findMaxStepNumberByRecipeId(recipeId) + 1;

        if (recipeStepRepository.existsByRecipeIdAndStepNumber(recipeId, stepNumber)) {
            throw new IllegalArgumentException("Step number already exists for this recipe");
        }

        RecipeStep step = new RecipeStep();
        step.setRecipe(recipe);
        step.setStepNumber(stepNumber);
        step.setInstruction(request.instruction());

        return recipeMapper.toStepResponse(recipeStepRepository.save(step));
    }

    @Transactional
    public RecipeStepResponse updateStep(
            UUID recipeId,
            UUID stepId,
            RecipeStepUpdateRequest request,
            UserPrincipal currentUser
    ) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        RecipeStep step = findStepOrThrow(recipeId, stepId);

        if (request.stepNumber() != null) {
            if (recipeStepRepository.existsByRecipeIdAndStepNumberAndIdNot(
                    recipeId, request.stepNumber(), stepId)) {
                throw new IllegalArgumentException("Step number already exists for this recipe");
            }
            step.setStepNumber(request.stepNumber());
        }
        if (request.instruction() != null) {
            step.setInstruction(request.instruction());
        }

        return recipeMapper.toStepResponse(recipeStepRepository.save(step));
    }

    @Transactional
    public void deleteStep(UUID recipeId, UUID stepId, UserPrincipal currentUser) {
        Recipe recipe = recipeService.findRecipeOrThrow(recipeId);
        accessHelper.assertCanModify(currentUser, recipe);

        RecipeStep step = findStepOrThrow(recipeId, stepId);
        recipeStepRepository.delete(step);
    }

    private RecipeStep findStepOrThrow(UUID recipeId, UUID stepId) {
        return recipeStepRepository.findByIdAndRecipeId(stepId, recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Step not found"));
    }
}
