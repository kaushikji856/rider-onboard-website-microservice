CREATE TABLE service_enquiries (
    id UUID PRIMARY KEY,
    enquiry_reference VARCHAR(32) NOT NULL,
    service_category VARCHAR(64) NOT NULL,
    service_item VARCHAR(64) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    company VARCHAR(200),
    email VARCHAR(320) NOT NULL,
    country_code VARCHAR(8) NOT NULL,
    mobile_number VARCHAR(16) NOT NULL,
    message TEXT NOT NULL,
    preferred_language VARCHAR(8),
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_service_enquiries_reference UNIQUE (enquiry_reference),
    CONSTRAINT chk_service_enquiries_status CHECK (status IN ('NEW', 'REPLIED')),
    CONSTRAINT chk_service_enquiries_language
        CHECK (preferred_language IS NULL OR preferred_language IN ('en', 'ar'))
);

CREATE INDEX idx_service_enquiries_created_at
    ON service_enquiries (created_at DESC);
CREATE INDEX idx_service_enquiries_status
    ON service_enquiries (status);
CREATE INDEX idx_service_enquiries_email
    ON service_enquiries (email);
CREATE INDEX idx_service_enquiries_mobile
    ON service_enquiries (country_code, mobile_number);

CREATE TABLE service_enquiry_replies (
    id UUID PRIMARY KEY,
    enquiry_id UUID NOT NULL,
    admin_user_id UUID NOT NULL,
    reply_body TEXT NOT NULL,
    email_status VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_service_enquiry_replies_enquiry
        FOREIGN KEY (enquiry_id) REFERENCES service_enquiries (id),
    CONSTRAINT fk_service_enquiry_replies_admin
        FOREIGN KEY (admin_user_id) REFERENCES admin_users (id),
    CONSTRAINT chk_service_enquiry_replies_email_status
        CHECK (email_status IN ('SENT', 'FAILED', 'SKIPPED'))
);

CREATE INDEX idx_service_enquiry_replies_enquiry
    ON service_enquiry_replies (enquiry_id, created_at);
