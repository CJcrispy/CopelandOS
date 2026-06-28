package com.copelandos.games.service;

import com.copelandos.games.dto.GameCreateRequest;
import com.copelandos.games.dto.GameResponse;
import com.copelandos.games.dto.GameUpdateRequest;
import com.copelandos.games.entity.Game;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.GameStatus;
import com.copelandos.games.entity.Platform;
import com.copelandos.games.mapper.GameMapper;
import com.copelandos.games.repository.GameRepository;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GameMapper gameMapper;

    @Mock
    private OwnedContentAccessHelper accessHelper;

    @InjectMocks
    private GameService gameService;

    @Test
    void createSetsOwnerAndSimplifiedFields() {
        UUID userId = UUID.randomUUID();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        User owner = new User();
        owner.setUsername("chris");
        when(accessHelper.resolveOwner(principal)).thenReturn(owner);

        Game saved = new Game();
        saved.setTitle("Hades");
        saved.setReleaseDate(LocalDate.of(2020, 9, 17));
        saved.setGameStatus(GameStatus.COMPLETED);
        saved.setGenre(GameGenre.ACTION);
        saved.setPlatform(Platform.SWITCH);
        saved.setVisibility(Visibility.PRIVATE);
        saved.setOwner(owner);
        when(gameRepository.save(any(Game.class))).thenReturn(saved);
        when(gameMapper.toResponse(saved)).thenReturn(
                new GameResponse(
                        UUID.randomUUID(),
                        saved.getTitle(),
                        saved.getReleaseDate(),
                        null,
                        saved.getGameStatus(),
                        saved.getGenre(),
                        saved.getPlatform(),
                        saved.getVisibility(),
                        userId,
                        owner.getUsername(),
                        null,
                        null
                )
        );

        var request = new GameCreateRequest(
                "Hades",
                LocalDate.of(2020, 9, 17),
                null,
                GameStatus.COMPLETED,
                GameGenre.ACTION,
                Platform.SWITCH,
                Visibility.PRIVATE
        );

        GameResponse response = gameService.create(request, principal);

        assertThat(response.title()).isEqualTo("Hades");
        assertThat(response.gameStatus()).isEqualTo(GameStatus.COMPLETED);
        assertThat(response.platform()).isEqualTo(Platform.SWITCH);
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void updateDeniesNonOwner() {
        UUID gameId = UUID.randomUUID();
        Game game = new Game();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        doThrow(new AccessDeniedException("denied"))
                .when(accessHelper).assertCanModify(principal, game);

        assertThatThrownBy(() -> gameService.update(gameId, new GameUpdateRequest(
                "Updated", null, null, null, null, null, null
        ), principal))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        UUID gameId = UUID.randomUUID();
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.getById(gameId, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
