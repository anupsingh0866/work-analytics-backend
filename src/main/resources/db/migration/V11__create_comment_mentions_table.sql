-- =============================================================================
-- V11__create_comment_mentions_table.sql
-- WorkAnalytics
--
-- Replaces the TEXT mentions column with a proper junction table.
-- This gives us:
--   - FK constraint → only valid user IDs stored
--   - Ability to query "all comments mentioning user X"
--   - Frontend can resolve @username from user_id
-- =============================================================================

-- Drop the old TEXT column from V10
ALTER TABLE task_comments DROP COLUMN IF EXISTS mentions;

-- Create the junction table
CREATE TABLE task_comment_mentions (
                                       id          BIGSERIAL   PRIMARY KEY,
                                       comment_id  BIGINT      NOT NULL REFERENCES task_comments(id) ON DELETE CASCADE,
                                       user_id     BIGINT      NOT NULL REFERENCES users(id)         ON DELETE CASCADE,
                                       created_at  TIMESTAMP   NOT NULL DEFAULT NOW(),
                                       CONSTRAINT uq_comment_mention UNIQUE (comment_id, user_id)
);

CREATE INDEX idx_comment_mentions_comment_id ON task_comment_mentions(comment_id);
CREATE INDEX idx_comment_mentions_user_id    ON task_comment_mentions(user_id);