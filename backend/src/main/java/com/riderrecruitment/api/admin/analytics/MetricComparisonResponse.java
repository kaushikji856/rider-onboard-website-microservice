package com.riderrecruitment.api.admin.analytics;

public record MetricComparisonResponse(
        long current,
        long previous,
        long absoluteChange,
        Double percentageChange
) {
    public static MetricComparisonResponse of(long current, long previous) {
        Double percentage;
        if (previous == 0) {
            percentage = current == 0 ? 0.0 : null;
        } else {
            percentage = ((current - previous) * 100.0) / previous;
        }
        return new MetricComparisonResponse(current, previous, current - previous, percentage);
    }
}
