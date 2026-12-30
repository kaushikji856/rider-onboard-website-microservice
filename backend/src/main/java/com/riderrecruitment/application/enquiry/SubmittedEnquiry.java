package com.riderrecruitment.application.enquiry;

import java.time.Instant;

public record SubmittedEnquiry(
        String enquiryReference,
        Instant submittedAt
) {
}
