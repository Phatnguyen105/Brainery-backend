DELIMITER //

CREATE PROCEDURE add_id_column_if_missing(IN target_table VARCHAR(64))
BEGIN
    DECLARE id_column_count INT DEFAULT 0;
    DECLARE id_primary_key_count INT DEFAULT 0;
    DECLARE primary_key_count INT DEFAULT 0;

    SELECT COUNT(*)
    INTO id_column_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = target_table
      AND column_name = 'id';

    IF id_column_count = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', target_table, '` ADD COLUMN `id` CHAR(36) NULL FIRST');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;

    SET @sql = CONCAT('UPDATE `', target_table, '` SET `id` = UUID() WHERE `id` IS NULL');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

    SET @sql = CONCAT('ALTER TABLE `', target_table, '` MODIFY `id` CHAR(36) NOT NULL');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

    SELECT COUNT(*)
    INTO id_primary_key_count
    FROM information_schema.key_column_usage
    WHERE table_schema = DATABASE()
      AND table_name = target_table
      AND constraint_name = 'PRIMARY'
      AND column_name = 'id';

    SELECT COUNT(*)
    INTO primary_key_count
    FROM information_schema.table_constraints
    WHERE table_schema = DATABASE()
      AND table_name = target_table
      AND constraint_type = 'PRIMARY KEY';

    IF id_primary_key_count = 0 THEN
        IF primary_key_count > 0 THEN
            SET @sql = CONCAT('ALTER TABLE `', target_table, '` DROP PRIMARY KEY');
            PREPARE stmt FROM @sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;

        SET @sql = CONCAT('ALTER TABLE `', target_table, '` ADD PRIMARY KEY (`id`)');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//

DELIMITER ;

CALL add_id_column_if_missing('refresh_tokens');
CALL add_id_column_if_missing('user_roles');

DROP PROCEDURE add_id_column_if_missing;
