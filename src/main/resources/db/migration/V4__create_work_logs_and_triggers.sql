-- =============================================================================
-- V4__create_work_logs_and_triggers.sql
-- WorkAnalytics
-- Work logs + triggers to keep denormalized counters in sync
-- =============================================================================

-- ---------------------------------------------------------------------------
-- WORK_LOGS
-- Each row = one work session logged by a user against a task.
-- project_id is denormalized here for efficient reporting queries
-- (avoids JOIN through tasks every time you want project-level hours).
-- ---------------------------------------------------------------------------

CREATE TABLE work_logs (
    id          BIGSERIAL       PRIMARY KEY,
    user_id     BIGINT          NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    task_id     BIGINT          NOT NULL REFERENCES tasks(id)    ON DELETE CASCADE,
    project_id  BIGINT          NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    hours       DECIMAL(8,2)    NOT NULL CHECK (hours > 0),
    description TEXT            NULL,
    log_date    DATE            NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted_at  TIMESTAMP       NULL    -- soft delete
);

CREATE INDEX idx_work_logs_user_id    ON work_logs(user_id);
CREATE INDEX idx_work_logs_task_id    ON work_logs(task_id);
CREATE INDEX idx_work_logs_project_id ON work_logs(project_id);
CREATE INDEX idx_work_logs_log_date   ON work_logs(log_date);
CREATE INDEX idx_work_logs_deleted_at ON work_logs(deleted_at);

CREATE TRIGGER trg_work_logs_updated_at
    BEFORE UPDATE ON work_logs
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ---------------------------------------------------------------------------
-- TRIGGER: Keep tasks.logged_hours in sync with work_logs
-- Fires after INSERT / UPDATE / DELETE on work_logs.
-- Recalculates sum of non-deleted hours for that task.
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_sync_task_logged_hours()
RETURNS TRIGGER AS $$
DECLARE
    v_task_id BIGINT;
BEGIN
    -- Determine which task_id to update
    IF TG_OP = 'DELETE' THEN
        v_task_id := OLD.task_id;
    ELSE
        v_task_id := NEW.task_id;
    END IF;

    UPDATE tasks
    SET logged_hours = COALESCE((
        SELECT SUM(hours)
        FROM work_logs
        WHERE task_id   = v_task_id
          AND deleted_at IS NULL
    ), 0.00)
    WHERE id = v_task_id;

    RETURN NULL; -- AFTER trigger, return value ignored
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_work_logs_sync_task_hours
    AFTER INSERT OR UPDATE OR DELETE ON work_logs
    FOR EACH ROW EXECUTE FUNCTION fn_sync_task_logged_hours();

-- ---------------------------------------------------------------------------
-- TRIGGER: Keep projects.progress in sync with average task progress.
-- Fires after INSERT / UPDATE / DELETE on tasks.
-- Only counts non-deleted tasks.
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_sync_project_progress()
RETURNS TRIGGER AS $$
DECLARE
    v_project_id BIGINT;
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_project_id := OLD.project_id;
    ELSE
        v_project_id := NEW.project_id;
    END IF;

    UPDATE projects
    SET
        progress = COALESCE((
            SELECT AVG(progress)
            FROM tasks
            WHERE project_id = v_project_id
              AND deleted_at  IS NULL
              AND parent_task_id IS NULL  -- top-level tasks only
        ), 0.00),
        task_count = (
            SELECT COUNT(*)
            FROM tasks
            WHERE project_id = v_project_id
              AND deleted_at  IS NULL
              AND parent_task_id IS NULL
        ),
        completed_task_count = (
            SELECT COUNT(*)
            FROM tasks
            WHERE project_id = v_project_id
              AND deleted_at  IS NULL
              AND parent_task_id IS NULL
              AND status = 'DONE'
        )
    WHERE id = v_project_id;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_tasks_sync_project_progress
    AFTER INSERT OR UPDATE OR DELETE ON tasks
    FOR EACH ROW EXECUTE FUNCTION fn_sync_project_progress();

-- ---------------------------------------------------------------------------
-- TRIGGER: Auto-set tasks.completed_date when status changes to DONE.
-- Also clears it if status moves back from DONE.
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_task_completed_date()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'DONE' AND (OLD.status IS DISTINCT FROM 'DONE') THEN
        NEW.completed_date := NOW();
    ELSIF NEW.status != 'DONE' AND OLD.status = 'DONE' THEN
        NEW.completed_date := NULL;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_tasks_completed_date
    BEFORE UPDATE OF status ON tasks
    FOR EACH ROW EXECUTE FUNCTION fn_task_completed_date();
