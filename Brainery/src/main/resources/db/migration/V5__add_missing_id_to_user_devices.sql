DELIMITER //

DROP PROCEDURE IF EXISTS add_id_column_if_missing//

CREATE PROCEDURE add_id_column_if_missing(IN target_table VARCHAR(64))
BEGIN
    DECLARE id_column_count INT DEFAULT 0;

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
END//

DELIMITER ;

CALL add_id_column_if_missing('user_devices');

DROP PROCEDURE add_id_column_if_missing;
