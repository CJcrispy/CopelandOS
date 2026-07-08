-- Align users.token_version with User.tokenVersion (Java long maps to BIGINT in Hibernate 6).
-- V9 created this column as INTEGER; Hibernate ddl-auto=validate expects BIGINT.

ALTER TABLE users
    ALTER COLUMN token_version TYPE BIGINT
    USING token_version::BIGINT;

ALTER TABLE users
    ALTER COLUMN token_version SET DEFAULT 0;

ALTER TABLE users
    ALTER COLUMN token_version SET NOT NULL;
