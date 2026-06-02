DELIMITER //

DROP PROCEDURE IF EXISTS add_column_if_missing//

CREATE PROCEDURE add_column_if_missing(
    IN target_table VARCHAR(64),
    IN target_column VARCHAR(64),
    IN column_definition VARCHAR(255)
)
BEGIN
    DECLARE column_count INT DEFAULT 0;

    SELECT COUNT(*)
    INTO column_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = target_table
      AND column_name = target_column;

    IF column_count = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', target_table, '` ADD COLUMN `', target_column, '` ', column_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//

DELIMITER ;

CALL add_column_if_missing('user_devices', 'device_token', 'VARCHAR(512) NULL');
CALL add_column_if_missing('user_devices', 'platform', 'VARCHAR(20) NULL');
CALL add_column_if_missing('user_devices', 'user_agent', 'VARCHAR(255) NULL');
CALL add_column_if_missing('user_devices', 'last_seen_at', 'TIMESTAMP NULL');

DROP PROCEDURE add_column_if_missing;
