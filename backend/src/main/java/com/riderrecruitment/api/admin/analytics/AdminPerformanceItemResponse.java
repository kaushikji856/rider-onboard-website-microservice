package com.riderrecruitment.api.admin.analytics;

import java.util.UUID;

public record AdminPerformanceItemResponse(
        UUID adminId,
        String adminName,
        long applicationsProcessed,
        long statusChanges,
        long applicationsReviewed,
        Double averageDecisionHours
) {
}
