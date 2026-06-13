ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_type VARCHAR(20);

CREATE INDEX IF NOT EXISTS idx_users_employee_type ON users(employee_type);
