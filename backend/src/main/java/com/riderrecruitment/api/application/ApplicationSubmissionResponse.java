package com.riderrecruitment.api.application;

import com.riderrecruitment.domain.application.ApplicationStatus;

import java.time.Instant;

public record ApplicationSubmissionResponse(
        String applicationReference,
        ApplicationStatus applicationStatus,
        Instant submittedAt
) {
}
