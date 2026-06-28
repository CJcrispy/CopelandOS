-- Games collection module

CREATE TABLE games (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title        VARCHAR(255) NOT NULL,
    description  TEXT,
    developer    VARCHAR(255),
    publisher    VARCHAR(255),
    release_date DATE,
    cover_image  VARCHAR(2048),
    status       VARCHAR(30) NOT NULL DEFAULT 'WISHLIST',
    visibility   VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT games_status_check CHECK (
        status IN ('WISHLIST', 'BACKLOG', 'PLAYING', 'COMPLETED', 'ONE_HUNDRED_PERCENT', 'DROPPED')
    ),
    CONSTRAINT games_visibility_check CHECK (visibility IN ('PUBLIC', 'FAMILY', 'PRIVATE'))
);

CREATE TABLE game_genres (
    game_id UUID NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    genre   VARCHAR(50) NOT NULL,
    PRIMARY KEY (game_id, genre),
    CONSTRAINT game_genres_genre_check CHECK (
        genre IN (
            'RPG', 'ACTION', 'ADVENTURE', 'SHOOTER', 'PUZZLE',
            'PLATFORMER', 'FIGHTING', 'STRATEGY', 'SIMULATION'
        )
    )
);

CREATE TABLE game_platforms (
    game_id  UUID NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    platform VARCHAR(50) NOT NULL,
    PRIMARY KEY (game_id, platform),
    CONSTRAINT game_platforms_platform_check CHECK (
        platform IN (
            'PC', 'STEAM', 'PS5', 'PS4', 'XBOX_SERIES_X', 'XBOX_ONE',
            'NINTENDO_SWITCH', 'MOBILE'
        )
    )
);

CREATE INDEX idx_games_owner_id ON games(owner_id);
CREATE INDEX idx_games_visibility ON games(visibility);
CREATE INDEX idx_games_status ON games(status);
CREATE INDEX idx_games_title ON games(title);
CREATE INDEX idx_game_genres_genre ON game_genres(genre);
CREATE INDEX idx_game_platforms_platform ON game_platforms(platform);
