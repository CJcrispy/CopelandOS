package com.copelandos.games.service;

import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.games.dto.GameCreateRequest;
import com.copelandos.games.dto.GameFilterCriteria;
import com.copelandos.games.dto.GameResponse;
import com.copelandos.games.dto.GameUpdateRequest;
import com.copelandos.games.entity.Game;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;
import com.copelandos.games.mapper.GameMapper;
import com.copelandos.games.repository.GameRepository;
import com.copelandos.games.specification.GameSpecification;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private final OwnedContentAccessHelper accessHelper;

    public GameService(
            GameRepository gameRepository,
            GameMapper gameMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
        this.accessHelper = accessHelper;
    }

    /**
     * Returns a paginated list of games visible to the caller, optionally filtered and sorted.
     *
     * @param currentUser authenticated caller, or {@code null} for guests (public games only)
     * @param criteria    optional filter criteria combined with AND semantics
     * @param pageable    pagination and sort parameters
     * @return page of game responses visible to the caller
     */
    @Transactional(readOnly = true)
    public PageResponse<GameResponse> list(UserPrincipal currentUser, GameFilterCriteria criteria, Pageable pageable) {
        Page<Game> page = gameRepository.findAll(
                GameSpecification.withFilters(currentUser, criteria),
                pageable
        );
        return PageResponse.from(page.map(gameMapper::toResponse));
    }

    /**
     * Returns a single game when the caller is permitted to view it.
     *
     * @param id          game identifier
     * @param currentUser authenticated caller, or {@code null} for guests
     * @return game response
     * @throws ResourceNotFoundException when the game does not exist
     */
    @Transactional(readOnly = true)
    public GameResponse getById(UUID id, UserPrincipal currentUser) {
        Game game = findGameOrThrow(id);
        accessHelper.assertCanView(currentUser, game, game.getVisibility());
        return gameMapper.toResponse(game);
    }

    /**
     * Creates a game owned by the authenticated user.
     *
     * @param request     validated create payload
     * @param currentUser authenticated caller
     * @return persisted game response
     */
    @Transactional
    public GameResponse create(GameCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);

        Game game = new Game();
        game.setTitle(request.title());
        game.setReleaseDate(request.releaseDate());
        game.setCoverImage(request.coverImage());
        game.setGameStatus(request.gameStatus() != null ? request.gameStatus() : GameStatus.WISHLIST);
        game.setGenre(request.genre() != null ? request.genre() : GameGenre.OTHER);
        game.setPlatform(request.platform() != null ? request.platform() : Platform.PC);
        game.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
        game.setOwner(owner);

        return gameMapper.toResponse(gameRepository.save(game));
    }

    /**
     * Partially updates a game when the caller is permitted to modify it.
     *
     * @param id          game identifier
     * @param request     validated patch payload; {@code null} fields are ignored
     * @param currentUser authenticated caller
     * @return updated game response
     * @throws ResourceNotFoundException when the game does not exist
     */
    @Transactional
    public GameResponse update(UUID id, GameUpdateRequest request, UserPrincipal currentUser) {
        Game game = findGameOrThrow(id);
        accessHelper.assertCanModify(currentUser, game);

        if (request.title() != null) {
            game.setTitle(request.title());
        }
        if (request.releaseDate() != null) {
            game.setReleaseDate(request.releaseDate());
        }
        if (request.coverImage() != null) {
            game.setCoverImage(request.coverImage());
        }
        if (request.gameStatus() != null) {
            game.setGameStatus(request.gameStatus());
        }
        if (request.genre() != null) {
            game.setGenre(request.genre());
        }
        if (request.platform() != null) {
            game.setPlatform(request.platform());
        }
        if (request.visibility() != null) {
            game.setVisibility(request.visibility());
        }

        return gameMapper.toResponse(gameRepository.save(game));
    }

    /**
     * Deletes a game when the caller is permitted to modify it.
     *
     * @param id          game identifier
     * @param currentUser authenticated caller
     * @throws ResourceNotFoundException when the game does not exist
     */
    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Game game = findGameOrThrow(id);
        accessHelper.assertCanModify(currentUser, game);
        gameRepository.delete(game);
    }

    private Game findGameOrThrow(UUID id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found"));
    }
}
