package com.copelandos.games.entity;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.entity.VisibilityAware;
import com.copelandos.common.enums.Visibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * A video game in a family member's personal library.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "games")
public class Game extends OwnedEntity implements VisibilityAware {

    @Column(nullable = false)
    private String title;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "cover_image", length = 2048)
    private String coverImage;

    @Enumerated(EnumType.STRING)
    @Column(name = "game_status", nullable = false, length = 30)
    private GameStatus gameStatus = GameStatus.WISHLIST;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private GameGenre genre = GameGenre.OTHER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Platform platform = Platform.PC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.PRIVATE;
}
