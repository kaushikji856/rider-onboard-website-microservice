package com.riderrecruitment.api.admin.analytics;

public record AnalyticsProcessingResponse(
        AnalyticsPeriodResponse period,
        DurationMetricResponse submissionToFirstReview,
        DurationMetricResponse submissionToShortlist,
        DurationMetricResponse submissionToDecision,
        DurationMetricResponse overallProcessing
) {
}
