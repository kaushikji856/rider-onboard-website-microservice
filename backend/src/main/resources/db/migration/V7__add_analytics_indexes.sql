CREATE INDEX idx_applications_created_at_status
    ON applications (created_at, application_status);

CREATE INDEX idx_application_status_history_application_status_changed
    ON application_status_history (application_id, new_status, changed_at);

CREATE INDEX idx_application_status_history_admin_changed
    ON application_status_history (changed_by_admin_id, changed_at);
