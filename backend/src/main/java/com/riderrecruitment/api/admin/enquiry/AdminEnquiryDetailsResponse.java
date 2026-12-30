package com.riderrecruitment.api.admin.enquiry;

import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminEnquiryDetailsResponse(
        UUID id,
        String enquiryReference,
        String serviceCategory,
        String serviceItem,
        String fullName,
        String company,
        String email,
        String countryCode,
        String mobileNumber,
        String message,
        String preferredLanguage,
        ServiceEnquiryStatus status,
        Instant submittedAt,
        Instant updatedAt,
        List<AdminEnquiryReplyResponse> replies
) {
}
