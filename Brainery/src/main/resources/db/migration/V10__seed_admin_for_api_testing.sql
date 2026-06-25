-- Normalize legacy enum text so JPA @Enumerated(EnumType.STRING) can read auth records.
ALTER TABLE users MODIFY status ENUM('ACTIVE','INACTIVE','BANNED') NOT NULL DEFAULT 'ACTIVE';

UPDATE roles SET id = role_id;
UPDATE roles SET name = UPPER(name);

-- Seed an explicit local admin account for API smoke tests.
-- Credentials: admin@brainery.local / Admin@123
INSERT INTO users (id, user_id, full_name, email, password_hash, status, created_at, modified_at, updated_at)
SELECT '33333333-3333-3333-3333-333333333333', '33333333-3333-3333-3333-333333333333', 'Brainery Admin', 'admin@brainery.local', '$2a$10$MdeXGv2TbchndwaKWuUGsOjApcjf4g8M/Vo8FRqELlQKVJr1Em3be', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@brainery.local');

INSERT INTO user_roles (id, user_role_id, user_id, role_id, created_at)
SELECT '44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444', '33333333-3333-3333-3333-333333333333', r.id, CURRENT_TIMESTAMP
FROM roles r
WHERE r.name = 'ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM user_roles ur
      WHERE ur.user_id = '33333333-3333-3333-3333-333333333333'
        AND ur.role_id = r.role_id
  );