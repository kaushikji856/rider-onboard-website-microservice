package com.riderrecruitment.api.admin.analytics;

import java.util.List;

public record AdminPerformancePageResponse(
        AnalyticsPeriodResponse period,
        List<AdminPerformanceItemResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
