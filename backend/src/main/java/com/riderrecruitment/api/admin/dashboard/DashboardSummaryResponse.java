package com.riderrecruitment.api.admin.dashboard;

public record DashboardSummaryResponse(
        long totalApplications,
        long newApplications,
        long underReview,
        long shortlisted,
        long approved,
        long rejected
) {
}
