-- Make submitter_id nullable so users can be deleted even with CLOSED complaints.
ALTER TABLE complaints ALTER COLUMN submitter_id BIGINT NULL;

-- Sync hod_user_id in departments from existing HOD users (fixes "No HOD" display).
-- Runs every startup but only updates rows where hod_user_id is still NULL.
UPDATE departments
SET hod_user_id = (
    SELECT id FROM users
    WHERE department_id = departments.id
      AND role = 'HOD'
    LIMIT 1
)
WHERE hod_user_id IS NULL;
