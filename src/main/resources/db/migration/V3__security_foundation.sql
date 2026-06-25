-- Evolve security foundation: roles, drop refresh/audit tables, add sample books table

-- Additional IAM permissions
INSERT INTO permissions (name, description) VALUES
    ('users:create', 'Create users'),
    ('users:delete', 'Delete users'),
    ('roles:manage', 'Change user roles'),
    ('settings:manage', 'Manage system settings'),
    ('permissions:manage', 'Manage permissions'),
    ('content:create', 'Create content'),
    ('content:edit-own', 'Edit own content'),
    ('content:delete-own', 'Delete own content'),
    ('content:read', 'Read non-public content')
ON CONFLICT (name) DO NOTHING;

-- MEMBER and GUEST roles
INSERT INTO roles (name, description) VALUES
    ('MEMBER', 'Family member with content management for own records'),
    ('GUEST', 'Anonymous visitor — public read only')
ON CONFLICT (name) DO NOTHING;

-- MEMBER permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'MEMBER'
  AND p.name IN ('content:create', 'content:edit-own', 'content:delete-own', 'content:read', 'users:read')
ON CONFLICT DO NOTHING;

-- GUEST has no assigned permissions (public endpoints are enforced in Spring Security + visibility)

DROP TABLE IF EXISTS refresh_tokens;
DROP TABLE IF EXISTS auth_audit_events;

-- Sample owned content table demonstrating OwnedEntity + Visibility pattern
CREATE TABLE books (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(255) NOT NULL,
    author      VARCHAR(255),
    visibility  VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT books_visibility_check CHECK (visibility IN ('PUBLIC', 'FAMILY', 'PRIVATE'))
);

CREATE INDEX idx_books_owner_id ON books(owner_id);
CREATE INDEX idx_books_visibility ON books(visibility);
