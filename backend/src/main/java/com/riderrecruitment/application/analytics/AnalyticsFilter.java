package com.riderrecruitment.application.analytics;

import com.riderrecruitment.domain.analytics.AnalyticsGranularity;
import com.riderrecruitment.domain.application.ApplicationStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AnalyticsFilter(
        LocalDate fromDate,
        LocalDate toDate,
        Instant fromInclusive,
        Instant toExclusive,
        LocalDate previousFromDate,
        LocalDate previousToDate,
        Instant previousFromInclusive,
        Instant previousToExclusive,
        AnalyticsGranularity granularity,
        ApplicationStatus status,
        UUID adminId,
        String applicationReference,
        int page,
        int size,
        String language
) {
}
