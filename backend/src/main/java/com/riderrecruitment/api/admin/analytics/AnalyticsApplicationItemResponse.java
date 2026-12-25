package com.riderrecruitment.api.admin.analytics;

import java.time.Instant;

public record AnalyticsApplicationItemResponse(
        String applicationReference,
        Instant submittedAt,
        String currentStatus,
        Instant firstReviewedAt,
        Instant shortlistedAt,
        Instant decidedAt,
        Double hoursToDecision
) {
}
