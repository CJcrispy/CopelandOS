package com.copelandos.recipes.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.recipes.dto.RecipeIngredientRequest;
import com.copelandos.recipes.dto.RecipeIngredientResponse;
import com.copelandos.recipes.dto.RecipeIngredientUpdateRequest;
import com.copelandos.recipes.service.RecipeIngredientService;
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
@RequestMapping("/api/recipes/{recipeId}/ingredients")
public class RecipeIngredientController {

    private final RecipeIngredientService recipeIngredientService;

    public RecipeIngredientController(RecipeIngredientService recipeIngredientService) {
        this.recipeIngredientService = recipeIngredientService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipeIngredientResponse>> addIngredient(
            @PathVariable UUID recipeId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeIngredientRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(recipeIngredientService.addIngredient(recipeId, request, principal)));
    }

    @PatchMapping("/{ingredientId}")
    public ResponseEntity<ApiResponse<RecipeIngredientResponse>> updateIngredient(
            @PathVariable UUID recipeId,
            @PathVariable UUID ingredientId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeIngredientUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                recipeIngredientService.updateIngredient(recipeId, ingredientId, request, principal)));
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Void> deleteIngredient(
            @PathVariable UUID recipeId,
            @PathVariable UUID ingredientId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        recipeIngredientService.deleteIngredient(recipeId, ingredientId, principal);
        return ResponseEntity.noContent().build();
    }
}
