package com.copelandos.colognes.dto;

import com.copelandos.colognes.entity.Cologne;
import com.copelandos.colognes.entity.Season;
import com.copelandos.common.enums.Visibility;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CologneResponse(
        UUID id,
        String name,
        String house,
        String imageUrl,
        String color,
        String topNotes,
        String heartNotes,
        String baseNotes,
        List<Season> seasons,
        Integer sizeMl,
        int remainingPercent,
        Integer rating,
        Visibility visibility,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {

    public static CologneResponse from(Cologne cologne) {
        return new CologneResponse(
                cologne.getId(),
                cologne.getName(),
                cologne.getHouse(),
                cologne.getImageUrl(),
                cologne.getColor(),
                cologne.getTopNotes(),
                cologne.getHeartNotes(),
                cologne.getBaseNotes(),
                cologne.getSeasons().stream().sorted().toList(),
                cologne.getSizeMl(),
                cologne.getRemainingPercent(),
                cologne.getRating(),
                cologne.getVisibility(),
                cologne.getOwner().getId(),
                cologne.getOwner().getUsername(),
                cologne.getCreatedAt(),
                cologne.getUpdatedAt()
        );
    }
}
