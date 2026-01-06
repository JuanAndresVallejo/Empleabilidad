ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'USER';

UPDATE users SET role = 'USER' WHERE role IS NULL;

UPDATE users SET password = '$2a$10$7EqJtq98hPqEX7fNZaFWoOaQ4/Ig7K2Dk9/6mqkZz7B7p7QxYkP7y'
WHERE username = 'demo';

INSERT INTO users (id, username, email, password, role)
VALUES ('44444444-4444-4444-4444-444444444444', 'admin', 'admin@example.com',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoOaQ4/Ig7K2Dk9/6mqkZz7B7p7QxYkP7y', 'ADMIN')
ON CONFLICT (username) DO NOTHING;
