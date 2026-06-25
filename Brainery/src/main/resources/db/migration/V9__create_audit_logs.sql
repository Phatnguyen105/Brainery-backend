CREATE TABLE IF NOT EXISTS audit_logs (
    audit_log_id CHAR(36) NOT NULL,
    user_id CHAR(36) NULL,
    actor_email VARCHAR(255) NULL,
    action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100) NULL,
    description VARCHAR(1000) NULL,
    ip_address VARCHAR(64) NULL,
    user_agent VARCHAR(512) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_log_id)
) ENGINE=InnoDB;

SET @schema_name = DATABASE();

SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'audit_log_id') = 0, 'ALTER TABLE audit_logs ADD COLUMN audit_log_id CHAR(36) NULL FIRST', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'user_id') = 0, 'ALTER TABLE audit_logs ADD COLUMN user_id CHAR(36) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'actor_email') = 0, 'ALTER TABLE audit_logs ADD COLUMN actor_email VARCHAR(255) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'action') = 0, 'ALTER TABLE audit_logs ADD COLUMN action VARCHAR(100) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'entity_name') = 0, 'ALTER TABLE audit_logs ADD COLUMN entity_name VARCHAR(100) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'entity_id') = 0, 'ALTER TABLE audit_logs ADD COLUMN entity_id VARCHAR(100) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'description') = 0, 'ALTER TABLE audit_logs ADD COLUMN description VARCHAR(1000) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'ip_address') = 0, 'ALTER TABLE audit_logs ADD COLUMN ip_address VARCHAR(64) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'user_agent') = 0, 'ALTER TABLE audit_logs ADD COLUMN user_agent VARCHAR(512) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'created_at') = 0, 'ALTER TABLE audit_logs ADD COLUMN created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'id') > 0, 'UPDATE audit_logs SET audit_log_id = id WHERE audit_log_id IS NULL OR audit_log_id = ''''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE audit_logs SET audit_log_id = UUID() WHERE audit_log_id IS NULL OR audit_log_id = '';
UPDATE audit_logs SET action = 'UNKNOWN' WHERE action IS NULL OR action = '';
UPDATE audit_logs SET entity_name = 'Unknown' WHERE entity_name IS NULL OR entity_name = '';
UPDATE audit_logs SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;

ALTER TABLE audit_logs MODIFY audit_log_id CHAR(36) NOT NULL;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND column_name = 'id') > 0, 'ALTER TABLE audit_logs MODIFY id CHAR(36) NULL', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
ALTER TABLE audit_logs MODIFY action VARCHAR(100) NOT NULL;
ALTER TABLE audit_logs MODIFY entity_name VARCHAR(100) NOT NULL;
ALTER TABLE audit_logs MODIFY created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_action') = 0, 'CREATE INDEX idx_audit_logs_action ON audit_logs (action)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_entity') = 0, 'CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_name, entity_id)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_user_id') = 0, 'CREATE INDEX idx_audit_logs_user_id ON audit_logs (user_id)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = @schema_name AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_created_at') = 0, 'CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO audit_logs (audit_log_id, user_id, actor_email, action, entity_name, entity_id, description, created_at)
SELECT '11111111-1111-1111-1111-111111111111', NULL, 'SYSTEM', 'SEED_DATA', 'AuditLog', '11111111-1111-1111-1111-111111111111', 'Seed audit log for API testing', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_logs WHERE audit_log_id = '11111111-1111-1111-1111-111111111111');

INSERT INTO audit_logs (audit_log_id, user_id, actor_email, action, entity_name, entity_id, description, created_at)
SELECT '22222222-2222-2222-2222-222222222222', NULL, 'admin@brainery.local', 'COURSE_PUBLISH', 'Course', '22222222-2222-2222-2222-222222222222', 'Demo course publish audit record', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_logs WHERE audit_log_id = '22222222-2222-2222-2222-222222222222');