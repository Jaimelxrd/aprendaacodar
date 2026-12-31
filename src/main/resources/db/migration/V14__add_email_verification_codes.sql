ALTER TABLE users ADD COLUMN email_verification_code_hash VARCHAR(100);
ALTER TABLE users ADD COLUMN email_verification_expires_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE users ADD COLUMN email_verification_sent_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE users ADD COLUMN email_verification_attempts INTEGER NOT NULL DEFAULT 0;
