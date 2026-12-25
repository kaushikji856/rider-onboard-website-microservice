ALTER TABLE applications DROP CONSTRAINT chk_applications_status;

ALTER TABLE applications
    ADD CONSTRAINT chk_applications_status
        CHECK (application_status IN ('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'APPROVED', 'REJECTED'));

ALTER TABLE application_status_history DROP CONSTRAINT chk_application_status_history_previous;

ALTER TABLE application_status_history
    ADD CONSTRAINT chk_application_status_history_previous
        CHECK (
            previous_status IS NULL
            OR previous_status IN ('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'APPROVED', 'REJECTED')
        );

ALTER TABLE application_status_history DROP CONSTRAINT chk_application_status_history_new;

ALTER TABLE application_status_history
    ADD CONSTRAINT chk_application_status_history_new
        CHECK (new_status IN ('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'APPROVED', 'REJECTED'));
