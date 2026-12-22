-- =============================================================================
-- V3__create_tasks_and_tags.sql
-- WorkAnalytics
-- Tasks (with self-referencing subtasks), tags, and junction table
-- =============================================================================

-- ---------------------------------------------------------------------------
-- TAGS
-- Global tag pool shared across all tasks.
-- Phase 2: could be scoped per project.
-- ---------------------------------------------------------------------------

CREATE TABLE tags (
    id          BIGSERIAL       PRIMARY KEY,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    color       VARCHAR(7)      NULL DEFAULT '#9b87f5',
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tags_name ON tags(name);

-- ---------------------------------------------------------------------------
-- TASKS
-- All tasks must belong to a project.
-- Subtasks: parent_task_id IS NOT NULL → type should be SUB_TASK.
-- assigned_to NULL means unassigned.
-- assigned_by: the user who created/assigned the task (MANAGER or self for EMPLOYEE).
-- sprint_id: reserved for Phase 2 sprint management.
-- ---------------------------------------------------------------------------

CREATE TABLE tasks (
    id              BIGSERIAL           PRIMARY KEY,
    title           VARCHAR(500)        NOT NULL,
    description     TEXT                NULL,

    -- Classification
    type            task_type           NOT NULL DEFAULT 'TASK',
    status          task_status         NOT NULL DEFAULT 'TO_DO',
    priority        priority_level      NOT NULL DEFAULT 'MEDIUM',

    -- Relationships
    project_id      BIGINT              NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    parent_task_id  BIGINT              NULL     REFERENCES tasks(id)    ON DELETE CASCADE,
    -- parent_task_id NOT NULL → subtask; type forced to SUB_TASK at app layer

    -- Assignment
    assigned_to     BIGINT              NULL     REFERENCES users(id)    ON DELETE SET NULL,
    -- SET NULL: if employee is deleted, task becomes unassigned
    assigned_by     BIGINT              NOT NULL REFERENCES users(id)    ON DELETE RESTRICT,
    -- RESTRICT: don't silently delete the user who assigned the task

    -- Estimation & Tracking
    estimated_hours DECIMAL(8,2)        NULL,
    logged_hours    DECIMAL(8,2)        NOT NULL DEFAULT 0.00,
    -- logged_hours: sum of work_logs.hours (maintained by trigger in V4)
    progress        DECIMAL(5,2)        NOT NULL DEFAULT 0.00
                                        CHECK (progress >= 0 AND progress <= 100),

    -- Timeline
    start_date      DATE                NULL,
    due_date        DATE                NULL,
    completed_date  TIMESTAMP           NULL,   -- set when status → DONE

    -- Agile fields (Phase 2)
    story_points    INTEGER             NULL,
    sprint_id       INTEGER             NULL,   -- FK to sprints table (Phase 2)

    -- Blocking
    is_blocked      BOOLEAN             NOT NULL DEFAULT FALSE,
    blocked_reason  TEXT                NULL,

    -- Ordering within project/status column (Kanban)
    order_index     INTEGER             NOT NULL DEFAULT 0,

    -- Audit
    created_at      TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP           NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMP           NULL    -- soft delete
);

-- Indexes
CREATE INDEX idx_tasks_project_id       ON tasks(project_id);
CREATE INDEX idx_tasks_assigned_to      ON tasks(assigned_to);
CREATE INDEX idx_tasks_assigned_by      ON tasks(assigned_by);
CREATE INDEX idx_tasks_status           ON tasks(status);
CREATE INDEX idx_tasks_type             ON tasks(type);
CREATE INDEX idx_tasks_priority         ON tasks(priority);
CREATE INDEX idx_tasks_parent_task_id   ON tasks(parent_task_id);
CREATE INDEX idx_tasks_due_date         ON tasks(due_date);
CREATE INDEX idx_tasks_deleted_at       ON tasks(deleted_at);
CREATE INDEX idx_tasks_sprint_id        ON tasks(sprint_id);       -- Phase 2 ready

CREATE TRIGGER trg_tasks_updated_at
    BEFORE UPDATE ON tasks
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ---------------------------------------------------------------------------
-- TASK_TAGS  (Many-to-Many: tasks ↔ tags)
-- ---------------------------------------------------------------------------

CREATE TABLE task_tags (
    id          BIGSERIAL   PRIMARY KEY,
    task_id     BIGINT      NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    tag_id      BIGINT      NOT NULL REFERENCES tags(id)  ON DELETE CASCADE,

    CONSTRAINT uq_task_tag UNIQUE (task_id, tag_id)
);

CREATE INDEX idx_task_tags_task_id ON task_tags(task_id);
CREATE INDEX idx_task_tags_tag_id  ON task_tags(tag_id);

-- ---------------------------------------------------------------------------
-- TASK_WATCHERS  (Many-to-Many: tasks ↔ users)
-- Users who follow a task receive notifications for updates/comments.
-- ---------------------------------------------------------------------------

CREATE TABLE task_watchers (
    id          BIGSERIAL   PRIMARY KEY,
    task_id     BIGINT      NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id     BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_task_watcher UNIQUE (task_id, user_id)
);

CREATE INDEX idx_task_watchers_task_id ON task_watchers(task_id);
CREATE INDEX idx_task_watchers_user_id ON task_watchers(user_id);

-- ---------------------------------------------------------------------------
-- TASK_COMMENTS
-- Nested replies supported via parent_comment_id.
-- mentions: array of user IDs mentioned in the comment (@mentions).
-- ---------------------------------------------------------------------------

CREATE TABLE task_comments (
    id                  BIGSERIAL   PRIMARY KEY,
    task_id             BIGINT      NOT NULL REFERENCES tasks(id)         ON DELETE CASCADE,
    user_id             BIGINT      NOT NULL REFERENCES users(id)         ON DELETE CASCADE,
    parent_comment_id   BIGINT      NULL     REFERENCES task_comments(id) ON DELETE CASCADE,
    comment             TEXT        NOT NULL,
    mentions            INTEGER[]   NOT NULL DEFAULT '{}',
    -- mentions: array of users.id that were @mentioned; used to fire MENTION notifications
    is_edited           BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP   NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMP   NULL    -- soft delete (show "deleted comment" placeholder)
);

CREATE INDEX idx_task_comments_task_id           ON task_comments(task_id);
CREATE INDEX idx_task_comments_user_id           ON task_comments(user_id);
CREATE INDEX idx_task_comments_parent_comment_id ON task_comments(parent_comment_id);

CREATE TRIGGER trg_task_comments_updated_at
    BEFORE UPDATE ON task_comments
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ---------------------------------------------------------------------------
-- TASK_ATTACHMENTS
-- Files uploaded to a task (stored in S3/Azure; only metadata here).
-- ---------------------------------------------------------------------------

CREATE TABLE task_attachments (
    id              BIGSERIAL       PRIMARY KEY,
    task_id         BIGINT          NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    uploaded_by     BIGINT          NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    file_name       VARCHAR(255)    NOT NULL,
    file_url        TEXT            NOT NULL,
    file_size       BIGINT          NOT NULL,   -- bytes
    file_type       VARCHAR(100)    NOT NULL,   -- MIME type
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_task_attachments_task_id     ON task_attachments(task_id);
CREATE INDEX idx_task_attachments_uploaded_by ON task_attachments(uploaded_by);
