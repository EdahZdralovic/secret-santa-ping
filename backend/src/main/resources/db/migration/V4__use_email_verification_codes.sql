
ALTER TABLE users
    RENAME COLUMN email_verification_token_hash TO email_verification_code_hash;

ALTER TABLE users
    ALTER COLUMN email_verification_code_hash TYPE VARCHAR(100),
    ADD COLUMN email_verification_failed_attempts INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN email_verification_locked_until TIMESTAMPTZ,
    ADD CONSTRAINT chk_email_verification_attempts CHECK (email_verification_failed_attempts >= 0);

UPDATE users
SET email_verification_code_hash = NULL,
    email_verification_expires_at = NULL,
    email_verification_requested_at = NULL;
