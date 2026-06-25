package com.copelandos.books.dto;

import com.copelandos.common.enums.Visibility;

import java.time.Instant;
import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        String author,
        Visibility visibility,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
