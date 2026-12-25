ALTER TABLE applicants
    ADD COLUMN preferred_language VARCHAR(8);

ALTER TABLE applicants
    ADD CONSTRAINT chk_applicants_preferred_language
        CHECK (preferred_language IS NULL OR preferred_language IN ('en', 'ar'));

CREATE TABLE notification_outbox (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    recipient_email VARCHAR(320) NOT NULL,
    language VARCHAR(16),
    payload TEXT NOT NULL,
    status VARCHAR(16) NOT NULL,
    attempt_count INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 5,
    next_attempt_at TIMESTAMPTZ NOT NULL,
    last_attempt_at TIMESTAMPTZ,
    last_error VARCHAR(500),
    idempotency_key VARCHAR(180) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    sent_at TIMESTAMPTZ,
    CONSTRAINT fk_notification_outbox_application
        FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT uq_notification_outbox_idempotency UNIQUE (idempotency_key),
    CONSTRAINT chk_notification_outbox_status
        CHECK (status IN ('PENDING', 'PROCESSING', 'SENT', 'FAILED')),
    CONSTRAINT chk_notification_outbox_event
        CHECK (event_type IN (
            'APPLICATION_RECEIVED_APPLICANT',
            'APPLICATION_RECEIVED_ADMIN',
            'APPLICATION_STATUS_CHANGED',
            'APPLICATION_APPROVED',
            'APPLICATION_REJECTED'
        )),
    CONSTRAINT chk_notification_outbox_language
        CHECK (language IS NULL OR language IN ('en', 'ar', 'bilingual'))
);

CREATE INDEX idx_notification_outbox_status_next_attempt
    ON notification_outbox (status, next_attempt_at);
CREATE INDEX idx_notification_outbox_application_id
    ON notification_outbox (application_id);
