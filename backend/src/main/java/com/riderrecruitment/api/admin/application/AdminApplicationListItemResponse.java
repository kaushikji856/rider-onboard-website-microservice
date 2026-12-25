package com.riderrecruitment.api.admin.application;

import com.riderrecruitment.domain.application.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminApplicationListItemResponse(
        UUID id,
        String applicationReference,
        String applicantName,
        String mobileNumber,
        String nationality,
        String city,
        Instant submittedAt,
        ApplicationStatus applicationStatus
) {
}
