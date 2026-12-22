-- =============================================================================
-- V8__add_implicit_enum_casts.sql
-- WorkAnalytics
--
-- Problem: Hibernate sends enum values as VARCHAR strings.
--          PostgreSQL custom enum types (priority_level, project_status, etc.)
--          do NOT accept VARCHAR by default — they require explicit casting.
--
-- Fix: Register implicit casts from character varying → each custom enum type.
--      WITH INOUT uses the enum's own input/output functions for conversion.
--      AS IMPLICIT means PostgreSQL will apply the cast automatically
--      whenever it sees a VARCHAR being assigned to an enum-typed column.
-- =============================================================================

CREATE CAST (character varying AS user_role)           WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS user_status)         WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS project_status)      WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS priority_level)      WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS task_type)           WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS task_status)         WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS achievement_rarity)  WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS theme_type)          WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS default_view_type)   WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS project_member_role) WITH INOUT AS IMPLICIT;
CREATE CAST (character varying AS notification_type)   WITH INOUT AS IMPLICIT;