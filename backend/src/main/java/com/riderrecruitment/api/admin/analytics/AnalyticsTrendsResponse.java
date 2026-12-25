package com.riderrecruitment.api.admin.analytics;

import java.util.List;

public record AnalyticsTrendsResponse(
        AnalyticsPeriodResponse period,
        String granularity,
        List<TrendPointResponse> current,
        List<TrendPointResponse> previous,
        MetricComparisonResponse comparison
) {
}
