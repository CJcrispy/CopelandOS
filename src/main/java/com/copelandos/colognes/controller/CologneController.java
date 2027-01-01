package com.copelandos.colognes.controller;

import com.copelandos.colognes.dto.CologneRequest;
import com.copelandos.colognes.dto.CologneResponse;
import com.copelandos.colognes.service.CologneService;
import com.copelandos.common.dto.ApiResponse;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/colognes")
public class CologneController {

    private final CologneService cologneService;

    public CologneController(CologneService cologneService) {
        this.cologneService = cologneService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CologneResponse>>> list(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(cologneService.list(principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CologneResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CologneRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(cologneService.create(request, principal)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CologneResponse>> replace(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CologneRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(cologneService.replace(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        cologneService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
