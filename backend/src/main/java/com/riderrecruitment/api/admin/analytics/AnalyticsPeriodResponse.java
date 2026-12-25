package com.riderrecruitment.api.admin.analytics;

public record AnalyticsPeriodResponse(
        String from,
        String to,
        String previousFrom,
        String previousTo
) {
}
