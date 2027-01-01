package com.copelandos.goals.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.goals.dto.GoalResponse;
import com.copelandos.goals.dto.GoalUpdateRequest;
import com.copelandos.goals.dto.GoalsCreateRequest;
import com.copelandos.goals.service.GoalService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalResponse>>> list(
            @RequestParam int year,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.list(year, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<List<GoalResponse>>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GoalsCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(goalService.create(request, principal)));
    }

    @PostMapping("/shuffle")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> shuffle(
            @RequestParam int year,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.shuffle(year, principal)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalResponse>> replace(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GoalUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.replace(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        goalService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
