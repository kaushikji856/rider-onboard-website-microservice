CREATE TABLE admin_users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    last_login_at TIMESTAMPTZ,
    CONSTRAINT uq_admin_users_email UNIQUE (email),
    CONSTRAINT chk_admin_users_role CHECK (role IN ('ADMIN'))
);

CREATE INDEX idx_admin_users_email ON admin_users (email);

CREATE TABLE admin_refresh_tokens (
    id UUID PRIMARY KEY,
    admin_user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_admin_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_admin_refresh_tokens_admin_user
        FOREIGN KEY (admin_user_id) REFERENCES admin_users (id)
);

CREATE INDEX idx_admin_refresh_tokens_admin_user_id ON admin_refresh_tokens (admin_user_id);
CREATE INDEX idx_admin_refresh_tokens_expires_at ON admin_refresh_tokens (expires_at);
