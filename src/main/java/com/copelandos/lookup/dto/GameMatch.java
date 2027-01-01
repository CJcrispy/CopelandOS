package com.copelandos.lookup.dto;

import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.Platform;

import java.time.LocalDate;
import java.util.List;

/**
 * A game found by name, for the user to pick and check. Nothing is saved.
 */
public record GameMatch(
        String title,
        LocalDate releaseDate,
        String coverImage,
        GameGenre genre,
        List<Platform> platforms
) {
}
