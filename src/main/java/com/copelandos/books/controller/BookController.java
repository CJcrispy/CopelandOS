package com.copelandos.books.controller;

import com.copelandos.books.dto.BookCreateRequest;
import com.copelandos.books.dto.BookFilterCriteria;
import com.copelandos.books.dto.BookResponse;
import com.copelandos.books.dto.BookUpdateRequest;
import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.books.service.BookService;
import com.copelandos.common.dto.ApiResponse;
import com.copelandos.common.dto.PageResponse;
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
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> list(
            @RequestParam(required = false) BookGenre genre,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) ReadingStatus readingStatus,
            @RequestParam(required = false) String title,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        BookFilterCriteria criteria = new BookFilterCriteria(genre, author, readingStatus, title);
        return ResponseEntity.ok(ApiResponse.ok(bookService.list(principal, criteria, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(bookService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(bookService.create(request, principal)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<BookResponse>> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(bookService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        bookService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
