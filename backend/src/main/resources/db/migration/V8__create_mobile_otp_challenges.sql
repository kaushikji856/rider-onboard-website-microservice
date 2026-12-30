CREATE TABLE mobile_otp_challenges (
    id UUID PRIMARY KEY,
    country_code VARCHAR(8) NOT NULL,
    mobile_number VARCHAR(16) NOT NULL,
    otp_hash VARCHAR(128) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    attempt_count INTEGER NOT NULL,
    send_count INTEGER NOT NULL,
    last_sent_at TIMESTAMPTZ NOT NULL,
    verified_at TIMESTAMPTZ,
    verification_token_hash VARCHAR(128),
    verification_expires_at TIMESTAMPTZ,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_mobile_otp_challenges_number
    ON mobile_otp_challenges (country_code, mobile_number, created_at DESC);

CREATE UNIQUE INDEX uq_mobile_otp_challenges_verification_token_hash
    ON mobile_otp_challenges (verification_token_hash)
    WHERE verification_token_hash IS NOT NULL;
