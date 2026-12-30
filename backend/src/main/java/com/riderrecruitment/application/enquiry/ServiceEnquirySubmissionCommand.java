package com.riderrecruitment.application.enquiry;

public record ServiceEnquirySubmissionCommand(
        String serviceCategory,
        String serviceItem,
        String fullName,
        String company,
        String email,
        String countryCode,
        String mobileNumber,
        String message,
        String preferredLanguage,
        String mobileVerificationToken
) {
}
