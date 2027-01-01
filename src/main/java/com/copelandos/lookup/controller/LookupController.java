package com.copelandos.lookup.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.lookup.dto.BookMatch;
import com.copelandos.lookup.dto.GameMatch;
import com.copelandos.lookup.service.LookupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Kept out of /api/books and /api/games, whose GETs are public: searches spend the server's quota. */
@RestController
@RequestMapping("/api/lookup")
public class LookupController {

    private final LookupService lookupService;

    public LookupController(LookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("/books")
    public ResponseEntity<ApiResponse<List<BookMatch>>> books(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(lookupService.findBooks(q)));
    }

    @GetMapping("/games")
    public ResponseEntity<ApiResponse<List<GameMatch>>> games(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(lookupService.findGames(q)));
    }
}
