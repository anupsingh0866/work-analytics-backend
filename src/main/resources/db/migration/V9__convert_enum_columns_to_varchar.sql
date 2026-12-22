-- =============================================================================
-- V9__convert_enum_columns_to_varchar.sql
-- WorkAnalytics
--
-- Converts all custom PostgreSQL enum columns to VARCHAR so Hibernate
-- @Enumerated(EnumType.STRING) works natively for both INSERT and SELECT.
--
-- Order matters:
--   1. Drop triggers that depend on tasks columns
--   2. Alter all enum columns to VARCHAR
--   3. Drop all custom enum types CASCADE (removes V8 casts + defaults too)
--   4. Recreate tasks triggers
-- =============================================================================

-- ── 1. Drop task triggers that reference tasks.status ────────────────────────
DROP TRIGGER IF EXISTS trg_tasks_completed_date        ON tasks;
DROP TRIGGER IF EXISTS trg_tasks_updated_at            ON tasks;
DROP TRIGGER IF EXISTS trg_tasks_sync_project_progress ON tasks;

-- ── 2. Alter all enum columns to VARCHAR ─────────────────────────────────────

-- users
ALTER TABLE users ALTER COLUMN role   TYPE VARCHAR(20) USING role::text;
ALTER TABLE users ALTER COLUMN status TYPE VARCHAR(20) USING status::text;

-- pending_users
ALTER TABLE pending_users ALTER COLUMN requested_role TYPE VARCHAR(20) USING requested_role::text;

-- projects
ALTER TABLE projects ALTER COLUMN status   TYPE VARCHAR(20) USING status::text;
ALTER TABLE projects ALTER COLUMN priority TYPE VARCHAR(20) USING priority::text;

-- project_members
ALTER TABLE project_members ALTER COLUMN role TYPE VARCHAR(20) USING role::text;

-- tasks
ALTER TABLE tasks ALTER COLUMN type     TYPE VARCHAR(30) USING type::text;
ALTER TABLE tasks ALTER COLUMN status   TYPE VARCHAR(30) USING status::text;
ALTER TABLE tasks ALTER COLUMN priority TYPE VARCHAR(20) USING priority::text;

-- notifications
ALTER TABLE notifications ALTER COLUMN type TYPE VARCHAR(50) USING type::text;

-- achievements
ALTER TABLE achievements ALTER COLUMN rarity TYPE VARCHAR(20) USING rarity::text;

-- user_settings
ALTER TABLE user_settings ALTER COLUMN theme             TYPE VARCHAR(10) USING theme::text;
ALTER TABLE user_settings ALTER COLUMN default_task_view TYPE VARCHAR(20) USING default_task_view::text;

-- ── 3. Drop custom enum types CASCADE ────────────────────────────────────────
-- CASCADE automatically drops:
--   - The implicit casts created in V8
--   - Any column DEFAULT expressions that reference the type
-- This is safe because all columns are now VARCHAR — types are truly unused.
DROP TYPE IF EXISTS user_role           CASCADE;
DROP TYPE IF EXISTS user_status         CASCADE;
DROP TYPE IF EXISTS project_status      CASCADE;
DROP TYPE IF EXISTS priority_level      CASCADE;
DROP TYPE IF EXISTS task_type           CASCADE;
DROP TYPE IF EXISTS task_status         CASCADE;
DROP TYPE IF EXISTS achievement_rarity  CASCADE;
DROP TYPE IF EXISTS theme_type          CASCADE;
DROP TYPE IF EXISTS default_view_type   CASCADE;
DROP TYPE IF EXISTS project_member_role CASCADE;
DROP TYPE IF EXISTS notification_type   CASCADE;

-- ── 4. Recreate task triggers (identical to V4) ───────────────────────────────


-- ---------------------------------------------------------------------------
-- TRIGGER: Keep projects.progress in sync with average task progress.
-- Fires after INSERT / UPDATE / DELETE on tasks.
-- Only counts non-deleted tasks.
-- ---------------------------------------------------------------------------

CREATE TRIGGER trg_tasks_updated_at
    BEFORE UPDATE ON tasks
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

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
