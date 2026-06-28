package com.copelandos.books.dto;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.common.enums.Visibility;

import java.time.Instant;
import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        String subtitle,
        String author,
        String coverImage,
        ReadingStatus readingStatus,
        BookGenre genre,
        Visibility visibility,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
