-- Yearly goals and their place on the owner's bingo card. Only the owner can see them.

CREATE TABLE goals (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    year        INTEGER NOT NULL,
    title       VARCHAR(100) NOT NULL,
    done        BOOLEAN NOT NULL DEFAULT FALSE,
    -- Square on the 5x5 card, left to right, top to bottom. 12 is the free middle square.
    -- NULL means the card was already full.
    square      INTEGER,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT goals_square_check CHECK (square BETWEEN 0 AND 24 AND square <> 12),
    -- Checked at commit, because a shuffle swaps squares one row at a time.
    CONSTRAINT goals_square_unique UNIQUE (owner_id, year, square) DEFERRABLE INITIALLY DEFERRED
);
