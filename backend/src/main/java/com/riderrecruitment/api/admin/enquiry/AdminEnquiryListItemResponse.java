package com.riderrecruitment.api.admin.enquiry;

import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminEnquiryListItemResponse(
        UUID id,
        String enquiryReference,
        String fullName,
        String company,
        String email,
        String countryCode,
        String mobileNumber,
        String serviceCategory,
        String serviceItem,
        ServiceEnquiryStatus status,
        Instant submittedAt
) {
}
