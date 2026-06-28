package com.copelandos.games.mapper;

import com.copelandos.games.dto.GameResponse;
import com.copelandos.games.entity.Game;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {

    public GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getReleaseDate(),
                game.getCoverImage(),
                game.getGameStatus(),
                game.getGenre(),
                game.getPlatform(),
                game.getVisibility(),
                game.getOwner().getId(),
                game.getOwner().getUsername(),
                game.getCreatedAt(),
                game.getUpdatedAt()
        );
    }
}
