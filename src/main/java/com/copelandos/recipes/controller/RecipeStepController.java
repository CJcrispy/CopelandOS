package com.copelandos.recipes.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.recipes.dto.RecipeStepRequest;
import com.copelandos.recipes.dto.RecipeStepResponse;
import com.copelandos.recipes.dto.RecipeStepUpdateRequest;
import com.copelandos.recipes.service.RecipeStepService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/recipes/{recipeId}/steps")
public class RecipeStepController {

    private final RecipeStepService recipeStepService;

    public RecipeStepController(RecipeStepService recipeStepService) {
        this.recipeStepService = recipeStepService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipeStepResponse>> addStep(
            @PathVariable UUID recipeId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeStepRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(recipeStepService.addStep(recipeId, request, principal)));
    }

    @PatchMapping("/{stepId}")
    public ResponseEntity<ApiResponse<RecipeStepResponse>> updateStep(
            @PathVariable UUID recipeId,
            @PathVariable UUID stepId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeStepUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                recipeStepService.updateStep(recipeId, stepId, request, principal)));
    }

    @DeleteMapping("/{stepId}")
    public ResponseEntity<Void> deleteStep(
            @PathVariable UUID recipeId,
            @PathVariable UUID stepId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        recipeStepService.deleteStep(recipeId, stepId, principal);
        return ResponseEntity.noContent().build();
    }
}
