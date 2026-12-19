-- Photos taken by the family, stored in the database so the existing backups cover them.
CREATE TABLE photos (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    data        BYTEA NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_photos_owner_id ON photos(owner_id);

ALTER TABLE recipes
    ADD COLUMN image_url  VARCHAR(2048),
    ADD COLUMN source_url VARCHAR(2048);

-- Real recipes list "salt" without an amount, and butter once for the dough and once for the icing.
ALTER TABLE recipe_ingredients
    ALTER COLUMN quantity DROP NOT NULL,
    DROP CONSTRAINT recipe_ingredients_recipe_ingredient_unique,
    ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0;

UPDATE recipe_ingredients ri
SET sort_order = numbered.rn
FROM (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY recipe_id ORDER BY created_at, id) AS rn
    FROM recipe_ingredients
) numbered
WHERE ri.id = numbered.id;
