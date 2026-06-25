-- Demo login accounts for local mobile testing.
-- Password for all accounts: Admin@123

INSERT INTO roles (id, name, created_at)
SELECT '10000000-0000-0000-0000-000000000001', 'STUDENT', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'STUDENT');

INSERT INTO roles (id, name, created_at)
SELECT '10000000-0000-0000-0000-000000000002', 'INSTRUCTOR', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'INSTRUCTOR');

INSERT INTO roles (id, name, created_at)
SELECT '10000000-0000-0000-0000-000000000003', 'ADMIN', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADMIN');

INSERT INTO users (id, full_name, email, phone_number, password_hash, status, created_at, updated_at, last_login_at)
SELECT
    '20000000-0000-0000-0000-000000000001',
    'Demo Student',
    'student@brainery.local',
    NULL,
    '$2a$10$MdeXGv2TbchndwaKWuUGsOjApcjf4g8M/Vo8FRqELlQKVJr1Em3be',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'student@brainery.local');

INSERT INTO users (id, full_name, email, phone_number, password_hash, status, created_at, updated_at, last_login_at)
SELECT
    '20000000-0000-0000-0000-000000000002',
    'Demo Instructor',
    'instructor@brainery.local',
    NULL,
    '$2a$10$MdeXGv2TbchndwaKWuUGsOjApcjf4g8M/Vo8FRqELlQKVJr1Em3be',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'instructor@brainery.local');

INSERT INTO users (id, full_name, email, phone_number, password_hash, status, created_at, updated_at, last_login_at)
SELECT
    '20000000-0000-0000-0000-000000000003',
    'Demo Admin',
    'admin@brainery.local',
    NULL,
    '$2a$10$MdeXGv2TbchndwaKWuUGsOjApcjf4g8M/Vo8FRqELlQKVJr1Em3be',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@brainery.local');

INSERT INTO user_roles (id, user_role_id, user_id, role_id, created_at)
SELECT '30000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', u.id, r.id, CURRENT_TIMESTAMP
FROM users u
JOIN roles r ON r.name = 'STUDENT'
WHERE u.email = 'student@brainery.local'
  AND NOT EXISTS (
      SELECT 1 FROM user_roles ur
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

INSERT INTO user_roles (id, user_role_id, user_id, role_id, created_at)
SELECT '30000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', u.id, r.id, CURRENT_TIMESTAMP
FROM users u
JOIN roles r ON r.name = 'INSTRUCTOR'
WHERE u.email = 'instructor@brainery.local'
  AND NOT EXISTS (
      SELECT 1 FROM user_roles ur
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

INSERT INTO user_roles (id, user_role_id, user_id, role_id, created_at)
SELECT '30000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000003', u.id, r.id, CURRENT_TIMESTAMP
FROM users u
JOIN roles r ON r.name = 'ADMIN'
WHERE u.email = 'admin@brainery.local'
  AND NOT EXISTS (
      SELECT 1 FROM user_roles ur
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

DELETE ur
FROM user_roles ur
JOIN users u ON u.id = ur.user_id
JOIN roles r ON r.id = ur.role_id
WHERE u.email = 'admin@brainery.local'
  AND r.name <> 'ADMIN';
