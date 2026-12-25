package com.riderrecruitment.api.admin.analytics;

import java.util.List;

public record AnalyticsApplicationPageResponse(
        AnalyticsPeriodResponse period,
        List<AnalyticsApplicationItemResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
