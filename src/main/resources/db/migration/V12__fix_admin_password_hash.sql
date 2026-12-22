-- =============================================================================
-- V12__fix_admin_password_hash.sql
-- WorkAnalytics
-- Replaces the broken bcrypt hash from V7 with a valid cost-12 hash of Admin@123.
-- Change this password immediately after first login on production.
-- =============================================================================

UPDATE users
SET password_hash = '$2a$12$l3rlCjax39GBsKahJtFxDupsflCl5xpdaTHHmrsRGOAgPEKxpPf86'
WHERE email = 'admin@workanalytics.com';
