INSERT INTO users (id, username, email, password)
VALUES ('11111111-1111-1111-1111-111111111111', 'demo', 'demo@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOaQ4/Ig7K2Dk9/6mqkZz7B7p7QxYkP7y');

INSERT INTO projects (id, owner_id, name, status, deleted)
VALUES ('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'Demo Project', 'DRAFT', FALSE);

INSERT INTO tasks (id, project_id, title, completed, deleted)
VALUES ('33333333-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', 'First task', FALSE, FALSE);
