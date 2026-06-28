-- Projects module: projects, tasks, labels

CREATE TABLE projects (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id        UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    status          VARCHAR(30) NOT NULL,
    priority        VARCHAR(20) NOT NULL,
    category        VARCHAR(30) NOT NULL,
    start_date      DATE,
    due_date        DATE,
    completed_date  DATE,
    cover_image     VARCHAR(2048),
    favorite        BOOLEAN NOT NULL DEFAULT FALSE,
    visibility      VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT projects_status_check CHECK (
        status IN ('IDEA', 'PLANNING', 'IN_PROGRESS', 'ON_HOLD', 'BLOCKED', 'COMPLETED', 'ARCHIVED')
    ),
    CONSTRAINT projects_priority_check CHECK (
        priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')
    ),
    CONSTRAINT projects_category_check CHECK (
        category IN (
            'SOFTWARE', 'HOME', 'ENGINEERING', 'DIY', 'ELECTRONICS', 'PRINTING_3D',
            'COSPLAY', 'WOODWORKING', 'AUTOMOTIVE', 'PERSONAL', 'OTHER'
        )
    ),
    CONSTRAINT projects_visibility_check CHECK (
        visibility IN ('PUBLIC', 'FAMILY', 'PRIVATE')
    ),
    CONSTRAINT projects_dates_check CHECK (
        start_date IS NULL OR due_date IS NULL OR due_date >= start_date
    )
);

CREATE INDEX idx_projects_owner_id ON projects(owner_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_priority ON projects(priority);
CREATE INDEX idx_projects_category ON projects(category);
CREATE INDEX idx_projects_favorite ON projects(favorite);
CREATE INDEX idx_projects_title ON projects(title);
CREATE INDEX idx_projects_due_date ON projects(due_date);

CREATE TABLE project_labels (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT project_labels_owner_name_unique UNIQUE (owner_id, name)
);

CREATE INDEX idx_project_labels_owner_id ON project_labels(owner_id);

CREATE TABLE project_label_assignments (
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    label_id   UUID NOT NULL REFERENCES project_labels(id) ON DELETE CASCADE,
    PRIMARY KEY (project_id, label_id)
);

CREATE TABLE project_tasks (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id  UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    status      VARCHAR(20) NOT NULL,
    priority    VARCHAR(20) NOT NULL,
    due_date    DATE,
    completed   BOOLEAN NOT NULL DEFAULT FALSE,
    position    INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT project_tasks_status_check CHECK (
        status IN ('TODO', 'IN_PROGRESS', 'REVIEW', 'DONE')
    ),
    CONSTRAINT project_tasks_priority_check CHECK (
        priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')
    )
);

CREATE INDEX idx_project_tasks_project_id ON project_tasks(project_id);
CREATE INDEX idx_project_tasks_owner_id ON project_tasks(owner_id);
CREATE INDEX idx_project_tasks_status ON project_tasks(status);
CREATE INDEX idx_project_tasks_position ON project_tasks(project_id, position);
