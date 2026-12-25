package com.riderrecruitment.api.admin.analytics;

public record AnalyticsOverviewResponse(
        AnalyticsPeriodResponse period,
        long totalApplications,
        long submittedInPeriod,
        long submitted,
        long underReview,
        long shortlisted,
        long approved,
        long rejected,
        long pending,
        MetricComparisonResponse submittedInPeriodComparison,
        MetricComparisonResponse submittedComparison,
        MetricComparisonResponse underReviewComparison,
        MetricComparisonResponse shortlistedComparison,
        MetricComparisonResponse approvedComparison,
        MetricComparisonResponse rejectedComparison,
        MetricComparisonResponse pendingComparison
) {
}
