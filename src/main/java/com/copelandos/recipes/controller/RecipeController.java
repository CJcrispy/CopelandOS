package com.copelandos.recipes.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.recipes.dto.RecipeCreateRequest;
import com.copelandos.recipes.dto.RecipeFilterCriteria;
import com.copelandos.recipes.dto.RecipeImportRequest;
import com.copelandos.recipes.dto.RecipeImportResponse;
import com.copelandos.recipes.dto.RecipeResponse;
import com.copelandos.recipes.dto.RecipeUpdateRequest;
import com.copelandos.recipes.entity.RecipeCategory;
import com.copelandos.recipes.service.RecipeImportService;
import com.copelandos.recipes.service.RecipeService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;
    private final RecipeImportService recipeImportService;

    public RecipeController(RecipeService recipeService, RecipeImportService recipeImportService) {
        this.recipeService = recipeService;
        this.recipeImportService = recipeImportService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<RecipeResponse>>> list(
            @RequestParam(required = false) RecipeCategory category,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String ingredient,
            @RequestParam(required = false) UUID owner,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        RecipeFilterCriteria criteria = new RecipeFilterCriteria(category, title, ingredient, owner);
        return ResponseEntity.ok(ApiResponse.ok(recipeService.list(principal, criteria, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipeResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(recipeService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipeResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(recipeService.create(request, principal)));
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<RecipeImportResponse>> importFromPage(
            @Valid @RequestBody RecipeImportRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(recipeImportService.importFrom(request.url())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipeResponse>> replace(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeCreateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(recipeService.replace(id, request, principal)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipeResponse>> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecipeUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(recipeService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        recipeService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
