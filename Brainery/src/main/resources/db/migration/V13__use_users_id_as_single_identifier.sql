ALTER TABLE audit_logs DROP FOREIGN KEY fk_audit_logs_user;
ALTER TABLE carts DROP FOREIGN KEY fk_carts_user;
ALTER TABLE comments DROP FOREIGN KEY fk_comments_user;
ALTER TABLE courses DROP FOREIGN KEY fk_courses_instructor;
ALTER TABLE downloaded_lessons DROP FOREIGN KEY fk_downloaded_lessons_user;
ALTER TABLE enrollments DROP FOREIGN KEY fk_enrollments_user;
ALTER TABLE learning_reminders DROP FOREIGN KEY fk_learning_reminders_user;
ALTER TABLE lesson_progress DROP FOREIGN KEY fk_lesson_progress_user;
ALTER TABLE notifications DROP FOREIGN KEY fk_notifications_user;
ALTER TABLE orders DROP FOREIGN KEY fk_orders_user;
ALTER TABLE refresh_tokens DROP FOREIGN KEY fk_refresh_tokens_user;
ALTER TABLE user_devices DROP FOREIGN KEY fk_user_devices_user;
ALTER TABLE user_profiles DROP FOREIGN KEY fk_user_profiles_user;
ALTER TABLE user_roles DROP FOREIGN KEY fk_user_roles_user;
ALTER TABLE user_social_links DROP FOREIGN KEY fk_user_social_links_user;
ALTER TABLE wishlists DROP FOREIGN KEY fk_wishlists_user;

UPDATE users
SET id = user_id
WHERE id IS NULL OR id <> user_id;

ALTER TABLE users DROP PRIMARY KEY;
ALTER TABLE users ADD PRIMARY KEY (id);

ALTER TABLE audit_logs
    ADD CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE carts
    ADD CONSTRAINT fk_carts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE comments
    ADD CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE courses
    ADD CONSTRAINT fk_courses_instructor FOREIGN KEY (instructor_id) REFERENCES users(id);
ALTER TABLE downloaded_lessons
    ADD CONSTRAINT fk_downloaded_lessons_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE enrollments
    ADD CONSTRAINT fk_enrollments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE learning_reminders
    ADD CONSTRAINT fk_learning_reminders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE lesson_progress
    ADD CONSTRAINT fk_lesson_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE notifications
    ADD CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE refresh_tokens
    ADD CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE user_devices
    ADD CONSTRAINT fk_user_devices_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE user_profiles
    ADD CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE user_roles
    ADD CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE user_social_links
    ADD CONSTRAINT fk_user_social_links_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE wishlists
    ADD CONSTRAINT fk_wishlists_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE users DROP COLUMN user_id;
