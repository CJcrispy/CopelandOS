package com.copelandos.games.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GameUpdateRequest(
        @Size(max = 255) String title,
        LocalDate releaseDate,
        @Size(max = 2048) String coverImage,
        GameStatus gameStatus,
        GameGenre genre,
        Platform platform,
        Visibility visibility
) {
}
