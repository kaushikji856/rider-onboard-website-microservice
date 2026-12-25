package com.riderrecruitment.api.admin.analytics;

public record FunnelStageResponse(
        String stage,
        long reachedCount,
        Double conversionFromPreviousPercent,
        Double dropOffFromPreviousPercent
) {
}
