-- Cologne collection module

CREATE TABLE colognes (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id           UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name               VARCHAR(255) NOT NULL,
    house              VARCHAR(255),
    image_url          VARCHAR(2048),
    color              VARCHAR(7) NOT NULL,
    top_notes          VARCHAR(500),
    heart_notes        VARCHAR(500),
    base_notes         VARCHAR(500),
    size_ml            INTEGER,
    remaining_percent  INTEGER NOT NULL DEFAULT 100,
    rating             INTEGER,
    visibility         VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT colognes_color_check CHECK (color ~ '^#[0-9a-f]{6}$'),
    CONSTRAINT colognes_size_check CHECK (size_ml > 0),
    CONSTRAINT colognes_remaining_check CHECK (remaining_percent BETWEEN 0 AND 100),
    CONSTRAINT colognes_rating_check CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT colognes_visibility_check CHECK (visibility IN ('PUBLIC', 'FAMILY', 'PRIVATE'))
);

CREATE INDEX idx_colognes_owner_id ON colognes(owner_id);

CREATE TABLE cologne_seasons (
    cologne_id UUID NOT NULL REFERENCES colognes(id) ON DELETE CASCADE,
    season     VARCHAR(10) NOT NULL,
    PRIMARY KEY (cologne_id, season),
    CONSTRAINT cologne_seasons_season_check CHECK (season IN ('SPRING', 'SUMMER', 'FALL', 'WINTER'))
);
