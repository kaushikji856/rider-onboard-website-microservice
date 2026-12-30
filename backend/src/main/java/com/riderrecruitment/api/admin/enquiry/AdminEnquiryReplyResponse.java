package com.riderrecruitment.api.admin.enquiry;

import com.riderrecruitment.domain.enquiry.EnquiryReplyEmailStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminEnquiryReplyResponse(
        UUID id,
        String replyBody,
        String repliedByName,
        String repliedByEmail,
        EnquiryReplyEmailStatus emailStatus,
        Instant repliedAt
) {
}
