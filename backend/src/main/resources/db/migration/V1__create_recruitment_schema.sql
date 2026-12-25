CREATE TABLE applicants (
    id UUID PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    date_of_birth DATE NOT NULL,
    nationality VARCHAR(100) NOT NULL,
    mobile_number VARCHAR(32) NOT NULL,
    email VARCHAR(320) NOT NULL,
    country VARCHAR(100) NOT NULL,
    city VARCHAR(120) NOT NULL,
    residential_address VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_applicants_email ON applicants (email);
CREATE INDEX idx_applicants_mobile_number ON applicants (mobile_number);

CREATE TABLE applications (
    id UUID PRIMARY KEY,
    application_reference VARCHAR(32) NOT NULL,
    applicant_id UUID NOT NULL,
    delivery_experience BOOLEAN NOT NULL,
    years_of_experience NUMERIC(4, 1),
    work_arrangement VARCHAR(32) NOT NULL,
    vehicle_type VARCHAR(32) NOT NULL,
    driving_licence_available VARCHAR(32) NOT NULL,
    application_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_applications_application_reference UNIQUE (application_reference),
    CONSTRAINT fk_applications_applicant
        FOREIGN KEY (applicant_id) REFERENCES applicants (id),
    CONSTRAINT chk_applications_work_arrangement
        CHECK (work_arrangement IN ('FULL_TIME', 'PART_TIME')),
    CONSTRAINT chk_applications_vehicle_type
        CHECK (vehicle_type IN ('BICYCLE', 'SCOOTER', 'MOTORCYCLE')),
    CONSTRAINT chk_applications_driving_licence
        CHECK (driving_licence_available IN ('YES', 'NO', 'NOT_APPLICABLE')),
    CONSTRAINT chk_applications_status
        CHECK (application_status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_applications_years_of_experience
        CHECK (
            (delivery_experience = FALSE AND years_of_experience IS NULL)
            OR (
                delivery_experience = TRUE
                AND years_of_experience IS NOT NULL
                AND years_of_experience >= 0.5
                AND years_of_experience <= 50.0
            )
        )
);

CREATE INDEX idx_applications_applicant_id ON applications (applicant_id);
CREATE INDEX idx_applications_status ON applications (application_status);
CREATE INDEX idx_applications_created_at ON applications (created_at);

CREATE TABLE documents (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    stored_filename VARCHAR(255) NOT NULL,
    file_extension VARCHAR(16) NOT NULL,
    content_type VARCHAR(127) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_key VARCHAR(512) NOT NULL,
    uploaded_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_documents_application
        FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT uq_documents_storage_key UNIQUE (storage_key),
    CONSTRAINT chk_documents_file_extension
        CHECK (file_extension IN ('pdf', 'xls', 'xlsx')),
    CONSTRAINT chk_documents_file_size
        CHECK (file_size > 0 AND file_size <= 5242880)
);

CREATE INDEX idx_documents_application_id ON documents (application_id);

CREATE TABLE application_status_history (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    previous_status VARCHAR(32),
    new_status VARCHAR(32) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_application_status_history_application
        FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT chk_application_status_history_previous
        CHECK (
            previous_status IS NULL
            OR previous_status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')
        ),
    CONSTRAINT chk_application_status_history_new
        CHECK (new_status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_application_status_history_application_id
    ON application_status_history (application_id);
CREATE INDEX idx_application_status_history_changed_at
    ON application_status_history (changed_at);
