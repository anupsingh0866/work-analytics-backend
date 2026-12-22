-- =============================================================================
-- V1__create_enums_and_users.sql
-- WorkAnalytics - Fresh Schema
-- All ENUMs and the core users table
-- =============================================================================

-- ---------------------------------------------------------------------------
-- ENUM TYPES
-- ---------------------------------------------------------------------------

CREATE TYPE user_role          AS ENUM ('EMPLOYEE', 'MANAGER', 'ADMIN');
CREATE TYPE user_status        AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED');
CREATE TYPE project_status     AS ENUM ('TO_DO', 'IN_PROGRESS', 'COMPLETED');
CREATE TYPE priority_level     AS ENUM ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL');
CREATE TYPE task_type          AS ENUM ('STORY', 'TASK', 'BUG', 'FEATURE', 'IMPROVEMENT', 'SUB_TASK', 'RESEARCH', 'DOCUMENTATION');
CREATE TYPE task_status        AS ENUM ('TO_DO', 'IN_PROGRESS', 'IN_REVIEW', 'IN_QA', 'IN_UAT', 'READY_FOR_RELEASE', 'DONE');
CREATE TYPE achievement_rarity AS ENUM ('COMMON', 'RARE', 'EPIC', 'LEGENDARY');
CREATE TYPE theme_type         AS ENUM ('LIGHT', 'DARK', 'AUTO');
CREATE TYPE default_view_type  AS ENUM ('LIST', 'KANBAN', 'CALENDAR');
CREATE TYPE project_member_role AS ENUM ('OWNER', 'LEAD', 'MEMBER', 'VIEWER');
CREATE TYPE notification_type  AS ENUM (
    'TASK_ASSIGNED',
    'TASK_UPDATED',
    'TASK_COMPLETED',
    'COMMENT_ADDED',
    'MENTION',
    'DEADLINE_REMINDER',
    'PROJECT_UPDATED',
    'ACHIEVEMENT_UNLOCKED'
);

-- ---------------------------------------------------------------------------
-- USERS
-- Core identity and gamification data.
-- ADMIN: platform super-user (can_manage_users always true)
-- MANAGER: can create projects, assign tasks, view team analytics
-- EMPLOYEE: can view/update assigned tasks, own profile
-- ---------------------------------------------------------------------------

CREATE TABLE users (
    id                  BIGSERIAL       PRIMARY KEY,

    -- Identity
    name                VARCHAR(255)    NOT NULL,
    email               VARCHAR(255)    NOT NULL UNIQUE,
    password_hash       VARCHAR(255)    NOT NULL,
    phone               VARCHAR(20)     NULL,
    avatar              TEXT            NULL,           -- URL or base64

    -- Role & Permissions
    role                user_role       NOT NULL DEFAULT 'EMPLOYEE',
    can_manage_users    BOOLEAN         NOT NULL DEFAULT FALSE,
    -- NOTE: ADMIN always has can_manage_users=TRUE (enforced at application layer)
    -- MANAGER can have can_manage_users=TRUE (granted by ADMIN)
    -- EMPLOYEE always has can_manage_users=FALSE

    -- Profile
    department          VARCHAR(100)    NULL,
    designation         VARCHAR(100)    NULL,           -- Job title
    location            VARCHAR(255)    NULL,
    bio                 TEXT            NULL,
    joining_date        DATE            NOT NULL DEFAULT CURRENT_DATE,

    -- Account State
    status              user_status     NOT NULL DEFAULT 'ACTIVE',
    is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
    last_active         TIMESTAMP       NULL,
    email_verified      BOOLEAN         NOT NULL DEFAULT FALSE,

    -- Password Reset
    reset_token         VARCHAR(255)    NULL,
    reset_token_expiry  TIMESTAMP       NULL,

    -- Gamification
    level               INTEGER         NOT NULL DEFAULT 1,
    xp                  INTEGER         NOT NULL DEFAULT 0,
    next_level_xp       INTEGER         NOT NULL DEFAULT 100,
    performance_score   DECIMAL(5,2)    NOT NULL DEFAULT 0.00,

    -- Audit
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMP       NULL       -- soft delete
);

-- Indexes
CREATE INDEX idx_users_email        ON users(email);
CREATE INDEX idx_users_role         ON users(role);
CREATE INDEX idx_users_status       ON users(status);
CREATE INDEX idx_users_department   ON users(department);
CREATE INDEX idx_users_is_active    ON users(is_active);
CREATE INDEX idx_users_deleted_at   ON users(deleted_at);

-- Auto-update updated_at
CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ---------------------------------------------------------------------------
-- PENDING USERS
-- Registration requests awaiting ADMIN/MANAGER approval.
-- On approval: row moves to users table.
-- On rejection: row is deleted.
-- ---------------------------------------------------------------------------

CREATE TABLE pending_users (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(255)    NOT NULL,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    phone           VARCHAR(20)     NULL,
    requested_role  user_role       NOT NULL DEFAULT 'EMPLOYEE',
    department      VARCHAR(100)    NULL,
    designation     VARCHAR(100)    NULL,
    request_date    TIMESTAMP       NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pending_users_email ON pending_users(email);

-- ---------------------------------------------------------------------------
-- REFRESH TOKENS
-- One user may have multiple active sessions (multi-device).
-- Revoke all on password change or explicit logout-all.
-- ---------------------------------------------------------------------------

CREATE TABLE refresh_tokens (
    id          BIGSERIAL       PRIMARY KEY,
    user_id     BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(500)    NOT NULL UNIQUE,
    expires_at  TIMESTAMP       NOT NULL,
    is_revoked  BOOLEAN         NOT NULL DEFAULT FALSE,
    ip_address  VARCHAR(45)     NULL,
    user_agent  TEXT            NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user_id    ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token      ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);
