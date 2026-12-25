ALTER TABLE applications
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE application_status_history
    ADD COLUMN changed_by_admin_id UUID;

ALTER TABLE application_status_history
    ADD CONSTRAINT fk_application_status_history_admin
        FOREIGN KEY (changed_by_admin_id) REFERENCES admin_users (id);

CREATE INDEX idx_application_status_history_admin_id
    ON application_status_history (changed_by_admin_id);

CREATE TABLE application_notes (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    admin_user_id UUID NOT NULL,
    note VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_application_notes_application
        FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT fk_application_notes_admin
        FOREIGN KEY (admin_user_id) REFERENCES admin_users (id),
    CONSTRAINT chk_application_notes_note
        CHECK (char_length(btrim(note)) > 0)
);

CREATE INDEX idx_application_notes_application_id ON application_notes (application_id);
CREATE INDEX idx_application_notes_admin_user_id ON application_notes (admin_user_id);
