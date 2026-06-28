package com.copelandos.games.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record GameResponse(
        UUID id,
        String title,
        LocalDate releaseDate,
        String coverImage,
        GameStatus gameStatus,
        GameGenre genre,
        Platform platform,
        Visibility visibility,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
