-- =============================================================================
-- V7__seed_data.sql
-- WorkAnalytics
-- Default achievements + default ADMIN user
-- =============================================================================

-- ---------------------------------------------------------------------------
-- DEFAULT ACHIEVEMENTS CATALOGUE
-- These are fixed by the product spec. Add more in a later migration.
-- ---------------------------------------------------------------------------

INSERT INTO achievements (name, description, icon, rarity, criteria_type, criteria_value, xp_reward) VALUES
-- Common
('First Steps',         'Complete your first task',                     'check-circle',  'COMMON',    'TASKS_COMPLETED',    1,    10),

-- Rare
('10 Day Streak',       'Maintain productivity for 10 consecutive days', 'fire',          'RARE',      'DAILY_STREAK',       10,   75),
('Team Player',         'Help 5 team members with their tasks',          'users',         'RARE',      'HELP_COUNT',         5,    50),

-- Epic
('Speed Demon',         'Complete 10 tasks in a single day',             'zap',           'EPIC',      'TASKS_IN_DAY',       10,   100),
('Task Master',         'Complete a total of 100 tasks',                 'target',        'EPIC',      'TASKS_COMPLETED',    100,  200),
('Perfectionist',       'Complete 50 tasks with 100% quality score',     'star',          'EPIC',      'PERFECT_TASKS',      50,   250),

-- Legendary
('Top Performer',       'Achieve 95%+ performance score for 3 months',  'trophy',        'LEGENDARY', 'PERFORMANCE_STREAK', 3,    500),
('Master Leader',       'Successfully lead 5 projects to completion',    'crown',         'LEGENDARY', 'PROJECTS_LED',       5,    1000);


-- ---------------------------------------------------------------------------
-- DEFAULT ADMIN USER
-- Password: Admin@123 (bcrypt hash — must be changed immediately after deploy)
-- This user cannot be deleted via API (enforced at service layer).
-- can_manage_users = TRUE by definition for ADMIN role.
-- ---------------------------------------------------------------------------

INSERT INTO users (
    name,
    email,
    password_hash,
    role,
    can_manage_users,
    status,
    is_active,
    email_verified,
    joining_date,
    department,
    designation
) VALUES (
    'System Administrator',
    'admin@workanalytics.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj7oW5yJQmqy',
    -- ↑ bcrypt hash of 'Admin@123' with cost 12
    -- IMPORTANT: Change this password immediately after first deployment
    'ADMIN',
    TRUE,
    'ACTIVE',
    TRUE,
    TRUE,
    CURRENT_DATE,
    'Administration',
    'System Administrator'
);

-- Create default settings for the admin user
INSERT INTO user_settings (user_id)
SELECT id FROM users WHERE email = 'admin@workanalytics.com';


-- ---------------------------------------------------------------------------
-- NOTES FOR BACKEND TEAM
-- ---------------------------------------------------------------------------
-- 1. When a new user is APPROVED (moved from pending_users → users),
--    automatically INSERT a row into user_settings with default values.
--
-- 2. When a MANAGER creates a project, automatically INSERT the manager
--    into project_members with role = 'OWNER'.
--
-- 3. XP award flow:
--    a. Service detects qualifying event (e.g., task DONE)
--    b. INSERT into xp_transactions
--    c. UPDATE users SET xp = xp + amount, check for level-up
--    d. Check user_achievements progress and unlock if criteria met
--    e. If achievement unlocked: INSERT notification (ACHIEVEMENT_UNLOCKED)
--
-- 4. Performance score (users.performance_score) recalculation:
--    Triggered by task completion. Formula (suggested):
--    (completed_tasks / total_assigned_tasks) * 100
--    Run as a scheduled job or on each task DONE event.
--
-- 5. performance_history snapshots:
--    Insert MONTHLY snapshot on 1st of each month via scheduled job.
--    Insert WEEKLY snapshot every Monday via scheduled job.
-- ---------------------------------------------------------------------------
