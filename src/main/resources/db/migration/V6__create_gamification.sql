-- =============================================================================
-- V6__create_gamification.sql
-- WorkAnalytics
-- Achievements, user_achievements, performance_history, xp_transactions
-- =============================================================================

-- ---------------------------------------------------------------------------
-- ACHIEVEMENTS
-- Master catalogue of all possible achievements in the system.
-- criteria_type + criteria_value: what the service layer checks to award.
-- xp_reward: XP added to users.xp when unlocked.
--
-- criteria_type examples:
--   TASKS_COMPLETED   → criteria_value = 1, 10, 100 ...
--   TASKS_IN_DAY      → criteria_value = 10
--   PERFORMANCE_STREAK → criteria_value = 3  (months)
--   DAILY_STREAK      → criteria_value = 10  (days)
--   HELP_COUNT        → criteria_value = 5   (team members helped)
--   PROJECTS_LED      → criteria_value = 5
-- ---------------------------------------------------------------------------

CREATE TABLE achievements (
    id              BIGSERIAL           PRIMARY KEY,
    name            VARCHAR(255)        NOT NULL,
    description     TEXT                NOT NULL,
    icon            VARCHAR(50)         NOT NULL,   -- lucide icon name or emoji
    rarity          achievement_rarity  NOT NULL,
    criteria_type   VARCHAR(50)         NOT NULL,
    criteria_value  INTEGER             NOT NULL,
    xp_reward       INTEGER             NOT NULL DEFAULT 0,
    created_at      TIMESTAMP           NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_achievements_rarity        ON achievements(rarity);
CREATE INDEX idx_achievements_criteria_type ON achievements(criteria_type);

-- ---------------------------------------------------------------------------
-- USER_ACHIEVEMENTS
-- Tracks each user's progress toward (and unlock of) each achievement.
-- progress: current count toward criteria_value.
-- unlocked: TRUE when progress >= achievements.criteria_value.
-- unlocked_at: when unlocked; NULL if still locked.
-- ---------------------------------------------------------------------------

CREATE TABLE user_achievements (
    id              BIGSERIAL   PRIMARY KEY,
    user_id         BIGINT      NOT NULL REFERENCES users(id)        ON DELETE CASCADE,
    achievement_id  BIGINT      NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    progress        INTEGER     NOT NULL DEFAULT 0,
    unlocked        BOOLEAN     NOT NULL DEFAULT FALSE,
    unlocked_at     TIMESTAMP   NULL,
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_user_achievement UNIQUE (user_id, achievement_id)
);

CREATE INDEX idx_user_achievements_user_id        ON user_achievements(user_id);
CREATE INDEX idx_user_achievements_achievement_id ON user_achievements(achievement_id);
CREATE INDEX idx_user_achievements_unlocked       ON user_achievements(unlocked);

-- ---------------------------------------------------------------------------
-- XP_TRANSACTIONS
-- Immutable ledger of all XP earned.
-- Summing this table gives the authoritative XP total
-- (users.xp is a denormalized cache updated by service layer).
--
-- reason examples: TASK_COMPLETED, ACHIEVEMENT_UNLOCKED, STREAK_BONUS
-- ---------------------------------------------------------------------------

CREATE TABLE xp_transactions (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount          INTEGER         NOT NULL,       -- positive = earned, negative = deducted
    reason          VARCHAR(100)    NOT NULL,
    related_type    VARCHAR(50)     NULL,           -- 'TASK' | 'ACHIEVEMENT' | etc.
    related_id      BIGINT          NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_xp_transactions_user_id ON xp_transactions(user_id);
CREATE INDEX idx_xp_transactions_reason  ON xp_transactions(reason);

-- ---------------------------------------------------------------------------
-- PERFORMANCE_HISTORY
-- Monthly/weekly snapshots of a user's performance score.
-- Used for the "Performance History" area chart in Profile screen.
-- period_type: 'WEEKLY' | 'MONTHLY'
-- period_date: first day of the week/month being recorded.
-- ---------------------------------------------------------------------------

CREATE TABLE performance_history (
    id                  BIGSERIAL       PRIMARY KEY,
    user_id             BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    period_type         VARCHAR(20)     NOT NULL CHECK (period_type IN ('WEEKLY', 'MONTHLY')),
    period_date         DATE            NOT NULL,
    performance_score   DECIMAL(5,2)    NOT NULL DEFAULT 0.00,
    tasks_completed     INTEGER         NOT NULL DEFAULT 0,
    tasks_total         INTEGER         NOT NULL DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),

    -- Only one snapshot per user per period type per date
    CONSTRAINT uq_perf_history UNIQUE (user_id, period_type, period_date)
);

CREATE INDEX idx_performance_history_user_id     ON performance_history(user_id);
CREATE INDEX idx_performance_history_period_date ON performance_history(period_date);
