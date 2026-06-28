-- Simplify books and games to lightweight personal collections

-- ===== BOOKS =====

ALTER TABLE books ADD COLUMN genre VARCHAR(50);

UPDATE books b
SET genre = (
    SELECT bg.genre
    FROM book_genres bg
    WHERE bg.book_id = b.id
    ORDER BY bg.genre
    LIMIT 1
);

UPDATE books SET genre = 'OTHER' WHERE genre IS NULL;

ALTER TABLE books ALTER COLUMN genre SET NOT NULL;

ALTER TABLE books DROP CONSTRAINT IF EXISTS books_page_count_check;

ALTER TABLE books
    DROP COLUMN IF EXISTS description,
    DROP COLUMN IF EXISTS isbn,
    DROP COLUMN IF EXISTS publisher,
    DROP COLUMN IF EXISTS publication_date,
    DROP COLUMN IF EXISTS page_count;

DROP TABLE IF EXISTS book_genres;

ALTER TABLE books ADD CONSTRAINT books_genre_check CHECK (
    genre IN (
        'FANTASY', 'SCIENCE_FICTION', 'MYSTERY', 'ROMANCE', 'HISTORY',
        'BIOGRAPHY', 'PROGRAMMING', 'MANGA', 'COMIC', 'HORROR', 'THRILLER', 'OTHER'
    )
);

CREATE INDEX idx_books_genre ON books(genre);

-- ===== GAMES =====

ALTER TABLE games ADD COLUMN genre VARCHAR(50);
ALTER TABLE games ADD COLUMN platform VARCHAR(50);

UPDATE games g
SET genre = (
    SELECT gg.genre
    FROM game_genres gg
    WHERE gg.game_id = g.id
    ORDER BY gg.genre
    LIMIT 1
);

UPDATE games g
SET platform = (
    SELECT gp.platform
    FROM game_platforms gp
    WHERE gp.game_id = g.id
    ORDER BY gp.platform
    LIMIT 1
);

UPDATE games SET platform = 'XBOX_SERIES' WHERE platform = 'XBOX_SERIES_X';
UPDATE games SET platform = 'SWITCH' WHERE platform = 'NINTENDO_SWITCH';

UPDATE games SET genre = 'OTHER' WHERE genre IS NULL;
UPDATE games SET platform = 'PC' WHERE platform IS NULL;

ALTER TABLE games ALTER COLUMN genre SET NOT NULL;
ALTER TABLE games ALTER COLUMN platform SET NOT NULL;

ALTER TABLE games RENAME COLUMN status TO game_status;

ALTER TABLE games DROP CONSTRAINT IF EXISTS games_status_check;

ALTER TABLE games
    DROP COLUMN IF EXISTS description,
    DROP COLUMN IF EXISTS developer,
    DROP COLUMN IF EXISTS publisher;

DROP TABLE IF EXISTS game_genres;
DROP TABLE IF EXISTS game_platforms;

ALTER TABLE games ADD CONSTRAINT games_game_status_check CHECK (
    game_status IN ('WISHLIST', 'BACKLOG', 'PLAYING', 'COMPLETED', 'ONE_HUNDRED_PERCENT', 'DROPPED')
);

ALTER TABLE games ADD CONSTRAINT games_genre_check CHECK (
    genre IN (
        'ACTION', 'ADVENTURE', 'RPG', 'SHOOTER', 'PLATFORMER', 'PUZZLE',
        'FIGHTING', 'STRATEGY', 'SIMULATION', 'HORROR', 'SPORTS', 'RACING', 'OTHER'
    )
);

ALTER TABLE games ADD CONSTRAINT games_platform_check CHECK (
    platform IN ('PC', 'STEAM', 'PS5', 'PS4', 'XBOX_SERIES', 'XBOX_ONE', 'SWITCH', 'MOBILE')
);

DROP INDEX IF EXISTS idx_games_status;
DROP INDEX IF EXISTS idx_game_genres_genre;
DROP INDEX IF EXISTS idx_game_platforms_platform;

CREATE INDEX idx_games_game_status ON games(game_status);
CREATE INDEX idx_games_genre ON games(genre);
CREATE INDEX idx_games_platform ON games(platform);
