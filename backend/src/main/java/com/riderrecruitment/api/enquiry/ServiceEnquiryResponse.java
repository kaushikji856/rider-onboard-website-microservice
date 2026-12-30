package com.riderrecruitment.api.enquiry;

import java.time.Instant;

public record ServiceEnquiryResponse(
        String enquiryReference,
        Instant submittedAt
) {
}
