UPDATE users
SET id = user_id
WHERE id IS NULL OR id <> user_id;
