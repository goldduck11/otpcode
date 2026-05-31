CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(40),
    telegram_chat_id VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT users_role_chk CHECK (role IN ('ADMIN', 'USER'))
);

CREATE TABLE IF NOT EXISTS otp_config (
    id BOOLEAN PRIMARY KEY NOT NULL,
    code_length INTEGER NOT NULL,
    expiry_seconds INTEGER NOT NULL,
    CONSTRAINT otp_config_singleton_chk CHECK (id = TRUE),
    CONSTRAINT otp_config_code_length_chk CHECK (code_length BETWEEN 4 AND 10),
    CONSTRAINT otp_config_expiry_chk CHECK (expiry_seconds BETWEEN 30 AND 1800)
);

CREATE TABLE IF NOT EXISTS otp_codes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    operation_id VARCHAR(120),
    code VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT otp_codes_status_chk CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED'))
);

CREATE INDEX IF NOT EXISTS idx_otp_codes_user_status ON otp_codes(user_id, status);
CREATE INDEX IF NOT EXISTS idx_otp_codes_operation ON otp_codes(operation_id);
