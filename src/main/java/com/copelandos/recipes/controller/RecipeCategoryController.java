package com.copelandos.recipes.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.recipes.dto.RecipeCategoryAddRequest;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.entity.RecipeCategory;
import com.copelandos.recipes.service.RecipeCategoryService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/recipes/{recipeId}/categories")
public class RecipeCategoryController {

    private final RecipeCategoryService recipeCategoryService;

    public RecipeCategoryController(RecipeCategoryService recipeCategoryService) {
        this.recipeCategoryService = recipeCategoryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipeResponse>> addCategory(
            @PathVariable UUID recipeId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeCategoryAddRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(recipeCategoryService.addCategory(recipeId, request, principal)));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<ApiResponse<RecipeResponse>> removeCategory(
            @PathVariable UUID recipeId,
            @PathVariable RecipeCategory categoryId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                recipeCategoryService.removeCategory(recipeId, categoryId, principal)));
    }
}
