-- Keep legacy refresh_token_id nullable because the current JPA entity uses id as the primary identifier.
ALTER TABLE refresh_tokens MODIFY refresh_token_id CHAR(36) NULL;