
-- 1. Add workspace_path column to store the local project directory

ALTER TABLE projects
    ADD COLUMN workspace_path VARCHAR(1000);
