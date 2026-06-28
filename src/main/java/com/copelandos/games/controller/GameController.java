package com.copelandos.games.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.games.dto.GameCreateRequest;
import com.copelandos.games.dto.GameFilterCriteria;
import com.copelandos.games.dto.GameResponse;
import com.copelandos.games.dto.GameUpdateRequest;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;
import com.copelandos.games.service.GameService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<GameResponse>>> list(
            @RequestParam(required = false) GameGenre genre,
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) GameStatus gameStatus,
            @RequestParam(required = false) String title,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        GameFilterCriteria criteria = new GameFilterCriteria(genre, platform, gameStatus, title);
        return ResponseEntity.ok(ApiResponse.ok(gameService.list(principal, criteria, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GameResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(gameService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GameResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GameCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(gameService.create(request, principal)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<GameResponse>> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GameUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(gameService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        gameService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
