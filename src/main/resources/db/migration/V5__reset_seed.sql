DELETE FROM refresh_tokens;
DELETE FROM audit_log;
DELETE FROM tasks;
DELETE FROM projects;
DELETE FROM users;

INSERT INTO users (id, username, email, password, role)
VALUES ('11111111-1111-1111-1111-111111111111', 'demo', 'demo@example.com',
        '$2y$10$IqeoOFplGMfn/iqVWAoP3O27xcyGt2m7tvnhGhXc5UsmwfkTyJaeO', 'USER');

INSERT INTO users (id, username, email, password, role)
VALUES ('44444444-4444-4444-4444-444444444444', 'admin', 'admin@example.com',
        '$2y$10$IqeoOFplGMfn/iqVWAoP3O27xcyGt2m7tvnhGhXc5UsmwfkTyJaeO', 'ADMIN');

INSERT INTO projects (id, owner_id, name, status, deleted)
VALUES ('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'Demo Project', 'DRAFT', FALSE);

INSERT INTO tasks (id, project_id, title, completed, deleted)
VALUES ('33333333-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', 'First task', FALSE, FALSE);
