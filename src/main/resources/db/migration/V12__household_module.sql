-- Household command center: people and the contacts that look after them.
-- PUBLIC is deliberately not an allowed visibility here.

CREATE TABLE people (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    birth_date  DATE,
    notes       TEXT,
    visibility  VARCHAR(20) NOT NULL DEFAULT 'FAMILY',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT people_visibility_check CHECK (visibility IN ('FAMILY', 'PRIVATE'))
);

CREATE INDEX idx_people_owner_id ON people(owner_id);

-- person_id NULL means the contact is for the whole household.
CREATE TABLE contacts (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    person_id     UUID REFERENCES people(id) ON DELETE SET NULL,
    name          VARCHAR(255) NOT NULL,
    category      VARCHAR(30) NOT NULL,
    organization  VARCHAR(255),
    phone         VARCHAR(50),
    email         VARCHAR(255),
    address       VARCHAR(500),
    notes         TEXT,
    visibility    VARCHAR(20) NOT NULL DEFAULT 'FAMILY',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT contacts_category_check CHECK (
        category IN ('DOCTOR', 'DENTIST', 'PHARMACY', 'SCHOOL', 'CHILDCARE', 'EMERGENCY', 'HOME_SERVICE', 'OTHER')
    ),
    CONSTRAINT contacts_visibility_check CHECK (visibility IN ('FAMILY', 'PRIVATE'))
);

CREATE INDEX idx_contacts_owner_id ON contacts(owner_id);
CREATE INDEX idx_contacts_person_id ON contacts(person_id);
