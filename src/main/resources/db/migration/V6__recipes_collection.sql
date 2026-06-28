-- Recipes / cookbook collection module

CREATE TABLE ingredients (
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE recipes (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id           UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title              VARCHAR(255) NOT NULL,
    description        TEXT,
    servings           INTEGER,
    prep_time_minutes  INTEGER,
    cook_time_minutes  INTEGER,
    visibility         VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT recipes_servings_check CHECK (servings IS NULL OR servings > 0),
    CONSTRAINT recipes_prep_time_check CHECK (prep_time_minutes IS NULL OR prep_time_minutes >= 0),
    CONSTRAINT recipes_cook_time_check CHECK (cook_time_minutes IS NULL OR cook_time_minutes >= 0),
    CONSTRAINT recipes_visibility_check CHECK (visibility IN ('PUBLIC', 'FAMILY', 'PRIVATE'))
);

CREATE TABLE recipe_categories (
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    category  VARCHAR(50) NOT NULL,
    PRIMARY KEY (recipe_id, category),
    CONSTRAINT recipe_categories_category_check CHECK (
        category IN (
            'BREAKFAST', 'LUNCH', 'DINNER', 'DESSERT', 'SNACK',
            'DRINK', 'HOLIDAY', 'VEGETARIAN', 'QUICK_MEAL'
        )
    )
);

CREATE TABLE recipe_ingredients (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id     UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE RESTRICT,
    quantity      VARCHAR(50) NOT NULL,
    unit          VARCHAR(50),
    CONSTRAINT recipe_ingredients_recipe_ingredient_unique UNIQUE (recipe_id, ingredient_id)
);

CREATE TABLE recipe_steps (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id   UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    step_number INTEGER NOT NULL,
    instruction TEXT NOT NULL,
    CONSTRAINT recipe_steps_step_number_check CHECK (step_number > 0),
    CONSTRAINT recipe_steps_recipe_step_unique UNIQUE (recipe_id, step_number)
);

CREATE INDEX idx_recipes_owner_id ON recipes(owner_id);
CREATE INDEX idx_recipes_visibility ON recipes(visibility);
CREATE INDEX idx_recipes_title ON recipes(title);
CREATE INDEX idx_recipe_categories_category ON recipe_categories(category);
CREATE INDEX idx_recipe_ingredients_recipe_id ON recipe_ingredients(recipe_id);
CREATE INDEX idx_recipe_ingredients_ingredient_id ON recipe_ingredients(ingredient_id);
CREATE INDEX idx_recipe_steps_recipe_id ON recipe_steps(recipe_id);
CREATE INDEX idx_ingredients_name ON ingredients(name);
