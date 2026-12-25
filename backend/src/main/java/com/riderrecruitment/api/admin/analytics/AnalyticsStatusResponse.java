package com.riderrecruitment.api.admin.analytics;

import java.util.List;

public record AnalyticsStatusResponse(
        AnalyticsPeriodResponse period,
        long currentStatusTotal,
        List<StatusCountResponse> currentDistribution,
        long historicalTransitionTotal,
        List<StatusCountResponse> historicalTransitions
) {
}
