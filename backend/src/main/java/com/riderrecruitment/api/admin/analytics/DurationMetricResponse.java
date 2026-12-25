package com.riderrecruitment.api.admin.analytics;

public record DurationMetricResponse(
        long sampleSize,
        Double averageHours,
        Double medianHours
) {
}
