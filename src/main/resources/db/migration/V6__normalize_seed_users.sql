UPDATE users SET username = LOWER(username), email = LOWER(email);

UPDATE users
SET password = '$2y$10$IqeoOFplGMfn/iqVWAoP3O27xcyGt2m7tvnhGhXc5UsmwfkTyJaeO'
WHERE username IN ('demo', 'admin');
