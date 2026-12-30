package com.riderrecruitment.api.admin.enquiry;

public record AdminEnquirySummaryResponse(
        long totalEnquiries,
        long newEnquiries,
        long repliedEnquiries
) {
}
