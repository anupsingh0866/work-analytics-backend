-- =============================================================================
-- V2__create_projects.sql
-- WorkAnalytics
-- Projects and project membership
-- =============================================================================

-- ---------------------------------------------------------------------------
-- PROJECTS
-- Created by MANAGER or ADMIN.
-- manager_id: the person responsible for the project (may differ from creator).
-- progress: auto-recalculated by trigger in V4 (task progress trigger).
-- ---------------------------------------------------------------------------

CREATE TABLE projects (
    id                  BIGSERIAL           PRIMARY KEY,
    name                VARCHAR(255)        NOT NULL,
    description         TEXT                NULL,

    -- State
    status              project_status      NOT NULL DEFAULT 'TO_DO',
    priority            priority_level      NOT NULL DEFAULT 'MEDIUM',
    is_archived         BOOLEAN             NOT NULL DEFAULT FALSE,

    -- Ownership
    manager_id          BIGINT              NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    -- RESTRICT: cannot delete a user who owns active projects; re-assign first

    -- Timeline
    start_date          DATE                NULL,
    end_date            DATE                NULL,       -- planned deadline
    actual_start_date   DATE                NULL,
    actual_end_date     DATE                NULL,

    -- Progress (auto-updated by task trigger)
    progress            DECIMAL(5,2)        NOT NULL DEFAULT 0.00,

    -- Budget (phase 2+)
    budget              DECIMAL(12,2)       NULL,
    spent_amount        DECIMAL(12,2)       NOT NULL DEFAULT 0.00,

    -- Cosmetics (used in frontend card display)
    color               VARCHAR(7)          NOT NULL DEFAULT '#9b87f5',
    icon                VARCHAR(50)         NULL,

    -- Denormalized counters (updated by triggers / service layer)
    task_count          INTEGER             NOT NULL DEFAULT 0,
    completed_task_count INTEGER            NOT NULL DEFAULT 0,

    -- Audit
    created_at          TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP           NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMP           NULL       -- soft delete
);

-- Indexes
CREATE INDEX idx_projects_manager_id  ON projects(manager_id);
CREATE INDEX idx_projects_status      ON projects(status);
CREATE INDEX idx_projects_priority    ON projects(priority);
CREATE INDEX idx_projects_is_archived ON projects(is_archived);
CREATE INDEX idx_projects_deleted_at  ON projects(deleted_at);
CREATE INDEX idx_projects_end_date    ON projects(end_date);

CREATE TRIGGER trg_projects_updated_at
    BEFORE UPDATE ON projects
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ---------------------------------------------------------------------------
-- PROJECT MEMBERS
-- Maps users to projects with a specific role.
-- OWNER   = manager_id of the project (auto-inserted when project is created)
-- LEAD    = technical lead assigned by manager
-- MEMBER  = regular team member
-- VIEWER  = read-only access
-- ---------------------------------------------------------------------------

CREATE TABLE project_members (
    id          BIGSERIAL           PRIMARY KEY,
    project_id  BIGINT              NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    user_id     BIGINT              NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    role        project_member_role NOT NULL DEFAULT 'MEMBER',
    joined_at   TIMESTAMP           NOT NULL DEFAULT NOW(),
    created_at  TIMESTAMP           NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_project_member UNIQUE (project_id, user_id)
);

CREATE INDEX idx_project_members_project_id ON project_members(project_id);
CREATE INDEX idx_project_members_user_id    ON project_members(user_id);
