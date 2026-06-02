DELIMITER //

DROP PROCEDURE IF EXISTS add_role_name_column_if_missing//

CREATE PROCEDURE add_role_name_column_if_missing()
BEGIN
    DECLARE name_column_count INT DEFAULT 0;
    DECLARE role_name_column_count INT DEFAULT 0;

    SELECT COUNT(*)
    INTO name_column_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'roles'
      AND column_name = 'name';

    IF name_column_count = 0 THEN
        ALTER TABLE roles ADD COLUMN name VARCHAR(30) NULL;
    END IF;

    SELECT COUNT(*)
    INTO role_name_column_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'roles'
      AND column_name = 'role_name';

    IF role_name_column_count > 0 THEN
        UPDATE roles SET name = role_name WHERE name IS NULL;
    END IF;

    UPDATE roles SET name = 'STUDENT' WHERE name IS NULL;
    ALTER TABLE roles MODIFY name VARCHAR(30) NOT NULL;
END//

DELIMITER ;

CALL add_role_name_column_if_missing();

DROP PROCEDURE add_role_name_column_if_missing;
