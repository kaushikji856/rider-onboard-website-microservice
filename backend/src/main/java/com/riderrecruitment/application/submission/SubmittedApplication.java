package com.riderrecruitment.application.submission;

import com.riderrecruitment.domain.application.ApplicationStatus;

import java.time.Instant;

public record SubmittedApplication(
        String applicationReference,
        ApplicationStatus applicationStatus,
        Instant submittedAt
) {
}
