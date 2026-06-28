package com.copelandos.games.dto;

import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;

public record GameFilterCriteria(
        GameGenre genre,
        Platform platform,
        GameStatus gameStatus,
        String title
) {
}
