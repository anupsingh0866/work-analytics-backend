-- =============================================================================
-- V10__fix_mentions_column.sql
-- WorkAnalytics
--
-- Problem: task_comments.mentions is integer[] but Hibernate sends jsonb
--          because of @JdbcTypeCode(SqlTypes.JSON) on a List<Integer> field.
--
-- Fix: Convert mentions to TEXT (comma-separated IDs).
--      Simpler, no type conflict, Hibernate handles it as plain VARCHAR.
--      e.g. "" = no mentions, "1,2,3" = mentioned user IDs 1, 2, 3
-- =============================================================================

ALTER TABLE task_comments
ALTER COLUMN mentions TYPE TEXT
    USING array_to_string(mentions, ',');

-- Set empty string as default instead of null
ALTER TABLE task_comments
    ALTER COLUMN mentions SET DEFAULT '';

-- Update any existing nulls to empty string
UPDATE task_comments SET mentions = '' WHERE mentions IS NULL;